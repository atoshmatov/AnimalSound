package uz.kidsbase.animalsound.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.SoundPool
import animalsound.shared.generated.resources.Res
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.context.GlobalContext
import java.io.File
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * SoundPool asosida: qisqa ovozlar oldindan yuklanadi, kechikishsiz ijro. Fayl yo'q bo'lsa jim.
 *
 * Ishonchlilik:
 * - Har yo'l faqat BIR marta yuklanadi (parallel preload/play bir xil [Deferred] ni kutadi).
 * - play() yuklanish tugashini (onLoadComplete) haqiqatan kutadi, polling/2s limit yo'q.
 * - SoundPool.play() ba'zan 0 qaytaradi (yuklanishdan so'ng darhol): bir necha marta qayta uriniladi.
 * - Yuklash player scope'ida: chaqiruvchi bekor qilinsa yuklash yarim yo'lda qolmaydi va yo'l "missing" bo'lib qolmaydi.
 */
class AndroidSoundPlayer(private val context: Context) : SoundPlayer {
    override var volume: Float = 1f

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private class Sample(val id: Int, val durationMs: Long)

    /** Yo'l -> yuklash natijasi (null = fayl yo'q / xato). */
    private val loads = ConcurrentHashMap<String, Deferred<Sample?>>()

    /** SoundPool sample id -> yuklandi (true) / xato (false). Listener load() qaytishidan oldin ham kelishi mumkin. */
    private val loaded = ConcurrentHashMap<Int, CompletableDeferred<Boolean>>()

    private fun loadedSignal(id: Int): CompletableDeferred<Boolean> = loaded.computeIfAbsent(id) { CompletableDeferred() }

    init {
        pool.setOnLoadCompleteListener { _, id, status -> loadedSignal(id).complete(status == 0) }
    }

    override suspend fun preload(paths: List<String>) {
        paths.forEach { loadAsync(it) }
    }

    private fun loadAsync(path: String): Deferred<Sample?> = loads.computeIfAbsent(path) {
        scope.async {
            try {
                val bytes = Res.readBytes(path)
                val file = File(context.cacheDir, "snd_" + path.replace('/', '_')).also { f ->
                    if (!f.exists() || f.length() != bytes.size.toLong()) f.writeBytes(bytes)
                }
                val duration = durationOf(file)
                val id = pool.load(file.absolutePath, 1)
                if (id == 0) null else Sample(id, duration)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }
    }

    /** Sample tayyor bo'lguncha kutadi. Fayl yo'q/xato/timeout bo'lsa null. */
    private suspend fun awaitReady(path: String): Sample? {
        val sample = loadAsync(path).await() ?: return null
        val ok = withTimeoutOrNull(LOAD_TIMEOUT_MS) { loadedSignal(sample.id).await() } ?: false
        if (!ok) {
            // Xato/timeout: keyingi safar qayta urinib ko'rish uchun keshdan olib tashlaymiz.
            loads.remove(path)
            loaded.remove(sample.id)
            pool.unload(sample.id)
            return null
        }
        return sample
    }

    private fun durationOf(file: File): Long = try {
        val r = MediaMetadataRetriever()
        try {
            r.setDataSource(file.absolutePath)
            r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: DEFAULT_DURATION_MS
        } finally {
            r.release()
        }
    } catch (_: Exception) {
        DEFAULT_DURATION_MS
    }

    /** Faol streamlar (SoundPool.play qaytargan id lar). Bir vaqtda faqat bittasi bo'lishi kerak. */
    private val activeStreams: MutableSet<Int> = Collections.newSetFromMap(ConcurrentHashMap())

    /** stopAll() har chaqirilganda oshadi: yuklanishni kutib turgan eski play() lar jim bo'ladi. */
    private val generation = AtomicInteger(0)

    /** SoundPool.play() 0 qaytarsa (yuklanganidan so'ng darhol bo'ladi) qisqa tanaffus bilan qayta urinadi. */
    private suspend fun startStream(id: Int, gen: Int): Int {
        repeat(PLAY_RETRIES) {
            if (gen != generation.get()) return 0
            val stream = pool.play(id, volume, volume, 1, 0, 1f)
            if (stream != 0) {
                activeStreams += stream
                return stream
            }
            delay(PLAY_RETRY_DELAY_MS)
        }
        return 0
    }

    private fun stopStream(stream: Int) {
        if (stream != 0 && activeStreams.remove(stream)) pool.stop(stream)
    }

    override suspend fun playAndAwait(path: String): Boolean {
        stopAll()
        val gen = generation.get()
        val sample = awaitReady(path) ?: return gen != generation.get() // almashtirilgan bo'lsa true: TTS fallback emas
        if (gen != generation.get()) return true
        val stream = startStream(sample.id, gen)
        if (stream == 0) return gen != generation.get()
        try {
            delay(sample.durationMs + TAIL_MS)
        } finally {
            stopStream(stream) // bekor qilinsa ham ovoz qolib ketmaydi
        }
        return true
    }

    override fun play(path: String) {
        stopAll()
        val gen = generation.get()
        scope.launch {
            val sample = awaitReady(path) ?: return@launch
            startStream(sample.id, gen)
        }
    }

    /** Hamma faol streamni haqiqatan to'xtatadi (autoPause emas). */
    override fun stopAll() {
        generation.incrementAndGet()
        activeStreams.toList().forEach { stopStream(it) }
    }

    private companion object {
        const val DEFAULT_DURATION_MS = 1500L
        const val TAIL_MS = 80L
        const val LOAD_TIMEOUT_MS = 6000L
        const val PLAY_RETRIES = 6
        const val PLAY_RETRY_DELAY_MS = 40L
    }

    override fun release() {
        stopAll()
        pool.release()
    }
}

actual fun createSoundPlayer(): SoundPlayer = AndroidSoundPlayer(GlobalContext.get().get<Context>())
