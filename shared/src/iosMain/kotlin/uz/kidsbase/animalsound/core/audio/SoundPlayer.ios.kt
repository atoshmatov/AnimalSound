package uz.kidsbase.animalsound.core.audio

import animalsound.shared.generated.resources.Res
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionMixWithOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.create

/**
 * AVAudioPlayer asosida. Fayl yo'q bo'lsa jim. (AVAudioPlayer .mp3/.m4a/.wav ni o'qiydi, .ogg ni EMAS.)
 *
 * Ishonchlilik:
 * - Hamma holat (players, generation) faqat Main thread'da o'zgaradi.
 * - Audio session: Playback + MixWithOthers (Ambient jim rejim tugmasida ovozni o'chirib qo'yardi);
 *   har ijrodan oldin qayta faollashtiriladi (qo'ng'iroq/Siri uzilishidan keyin play() false qaytarardi).
 * - Bir yo'l faqat bir marta yuklanadi; bekor qilingan yuklash yo'lni "missing" qilib qo'ymaydi.
 * - Eski ijroning finally bloki yangi ijroni (xuddi shu fayl) to'xtatib qo'ymaydi ([playToken]).
 */
@OptIn(ExperimentalForeignApi::class, ExperimentalCoroutinesApi::class)
class IosSoundPlayer : SoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val loads = mutableMapOf<String, Deferred<AVAudioPlayer?>>()

    override var volume: Float = 1f

    /** stopAll() har chaqirilganda oshadi: yuklanishni kutib turgan eski play() lar jim bo'ladi. */
    private var generation = 0

    /** Har ijro boshlanganda oshadi: faqat o'z ijrosini to'xtatish uchun. */
    private var playToken = 0

    init {
        // AVAudioSession.setActive birinchi marta yuzlab ms olishi mumkin: main thread'da emas.
        scope.launch(Dispatchers.Default) {
            configureSession()
        }
    }

    override fun warmUp() {
        configureSession()
        // CoreAudio/AVAudioPlayer'ni birinchi marta ishga tushirish og'ir: kichik jim WAV bilan isitamiz.
        val wav = silentWav()
        wav.usePinned {
            val data = NSData.create(bytes = it.addressOf(0), length = wav.size.toULong())
            AVAudioPlayer(data = data, error = null).prepareToPlay()
        }
    }

    private fun silentWav(): ByteArray {
        val samples = 800 // 100ms @ 8kHz, 8-bit
        val b = ByteArray(44 + samples) { 0 }
        fun put(off: Int, v: Int, n: Int) { for (i in 0 until n) b[off + i] = ((v shr (8 * i)) and 0xFF).toByte() }
        "RIFF".forEachIndexed { i, c -> b[i] = c.code.toByte() }
        put(4, 36 + samples, 4)
        "WAVEfmt ".forEachIndexed { i, c -> b[8 + i] = c.code.toByte() }
        put(16, 16, 4); put(20, 1, 2); put(22, 1, 2); put(24, 8000, 4); put(28, 8000, 4); put(32, 1, 2); put(34, 8, 2)
        "data".forEachIndexed { i, c -> b[36 + i] = c.code.toByte() }
        put(40, samples, 4)
        for (i in 0 until samples) b[44 + i] = 0x80.toByte() // 8-bit PCM sukunat
        return b
    }

    private fun configureSession() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(
            AVAudioSessionCategoryPlayback,
            withOptions = AVAudioSessionCategoryOptionMixWithOthers,
            error = null
        )
        session.setActive(true, error = null)
    }

    override suspend fun preload(paths: List<String>) = withContext(Dispatchers.Main) {
        paths.forEach { loadAsync(it) }
    }

    private fun loadAsync(path: String): Deferred<AVAudioPlayer?> = loads.getOrPut(path) {
        // Yuklash/dekodlash (Res.readBytes + AVAudioPlayer init) main thread'ni qotirmasin: Default'da.
        scope.async(Dispatchers.Default) {
            try {
                val bytes = Res.readBytes(path)
                val data = bytes.usePinned {
                    NSData.create(
                        bytes = it.addressOf(0),
                        length = bytes.size.toULong()
                    )
                }
                AVAudioPlayer(data = data, error = null).also { it.prepareToPlay() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                null
            }
        }
    }

    /** AVAudioPlayer.play() false qaytarsa (session o'chgan) sessionni qayta faollashtirib yana urinadi. */
    private fun start(player: AVAudioPlayer): Boolean {
        player.volume = volume
        player.currentTime = 0.0
        if (player.play()) return true
        configureSession()
        player.prepareToPlay()
        return player.play()
    }

    override suspend fun playAndAwait(path: String): Boolean = withContext(Dispatchers.Main) {
        stopAll()
        val gen = generation
        val player = loadAsync(path).await()
        if (gen != generation) return@withContext true // almashtirildi: jim, TTS fallback emas
        if (player == null) return@withContext false
        AVAudioSession.sharedInstance().setActive(true, error = null)
        if (!start(player)) return@withContext false
        val token = ++playToken
        try {
            // Haqiqiy tugashni kutamiz (davomiylik + zaxira), lekin cheksiz emas.
            val maxMs = (player.duration * 1000).toLong() + 600L
            var waited = 0L
            delay(MIN_WAIT_MS)
            waited += MIN_WAIT_MS
            while (player.playing && waited < maxMs) {
                delay(POLL_MS)
                waited += POLL_MS
            }
        } finally {
            if (token == playToken) player.stop() // bekor qilinsa ham ovoz qolib ketmaydi
        }
        true
    }

    override fun play(path: String) {
        stopAll()
        val gen = generation
        scope.launch {
            val player = loadAsync(path).await() ?: return@launch
            if (gen != generation) return@launch
            if (start(player)) playToken++
        }
    }

    override fun stopAll() {
        generation++
        playToken++
        loads.values.forEach { d ->
            if (d.isCompleted && !d.isCancelled) {
                d.getCompleted()?.let {
                    it.stop()
                    it.currentTime = 0.0
                }
            }
        }
    }

    override fun release() {
        stopAll()
        loads.clear()
    }

    private companion object {
        const val MIN_WAIT_MS = 100L
        const val POLL_MS = 40L
    }
}

actual fun createSoundPlayer(): SoundPlayer = IosSoundPlayer()
