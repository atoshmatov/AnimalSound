package uz.kidsbase.animalsound.core.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.context.GlobalContext
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

/** TextToSpeech asosida. Til/dvigatel yo'q bo'lsa speak() false qaytaradi (crash yo'q). */
class AndroidTtsEngine(context: Context) : TtsEngine {
    private val ready = CompletableDeferred<Boolean>()
    private val pending = HashMap<String, (Boolean) -> Unit>()
    private var tts: TextToSpeech? = try {
        TextToSpeech(context.applicationContext) { status -> ready.complete(status == TextToSpeech.SUCCESS) }
    } catch (_: Throwable) {
        ready.complete(false)
        null
    }

    init {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) = finish(utteranceId, true)

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = finish(utteranceId, false)
            override fun onError(utteranceId: String?, errorCode: Int) = finish(utteranceId, false)
            override fun onStop(utteranceId: String?, interrupted: Boolean) =
                finish(utteranceId, false)
        })
    }

    private fun finish(id: String?, ok: Boolean) {
        val cb = synchronized(pending) { pending.remove(id) } ?: return
        cb(ok)
    }

    override suspend fun speak(
        text: String,
        languageTag: String,
        volume: Float,
        rate: Float,
        pitch: Float
    ): Boolean {
        val engine = tts ?: return false
        if (withTimeoutOrNull(INIT_TIMEOUT_MS) { ready.await() } != true) return false
        return try {
            val support = engine.setLanguage(Locale.forLanguageTag(languageTag))
            if (support == TextToSpeech.LANG_MISSING_DATA || support == TextToSpeech.LANG_NOT_SUPPORTED) return false
            engine.setSpeechRate(rate)
            engine.setPitch(pitch)
            val id = UUID.randomUUID().toString()
            val params = Bundle().apply {
                putFloat(
                    TextToSpeech.Engine.KEY_PARAM_VOLUME,
                    volume.coerceIn(0f, 1f)
                )
            }
            suspendCancellableCoroutine { cont ->
                synchronized(pending) { pending[id] = { ok -> if (cont.isActive) cont.resume(ok) } }
                cont.invokeOnCancellation {
                    synchronized(pending) { pending.remove(id) }
                    engine.stop()
                }
                if (engine.speak(
                        text,
                        TextToSpeech.QUEUE_FLUSH,
                        params,
                        id
                    ) != TextToSpeech.SUCCESS
                ) {
                    synchronized(pending) { pending.remove(id) }
                    if (cont.isActive) cont.resume(false)
                }
            }
        } catch (_: Throwable) {
            false
        }
    }

    override fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
    }

    override fun release() {
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
    }

    private companion object {
        const val INIT_TIMEOUT_MS = 3000L
    }
}

actual fun createTtsEngine(): TtsEngine = AndroidTtsEngine(GlobalContext.get().get<Context>())
