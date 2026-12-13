package uz.kidsbase.animalsound.core.audio

import kotlinx.coroutines.delay

import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate

/** AVSpeechSynthesizer asosida. Til qurilmada yo'q bo'lsa false (jim). */
class IosTtsEngine : TtsEngine {
    // Lazy: yaratilishi og'ir; asosan warmUp() (background) da yaratiladi.
    private val synthLazy = lazy { AVSpeechSynthesizer() }
    private val synthesizer get() = synthLazy.value

    override fun warmUp() {
        val voice = AVSpeechSynthesisVoice.voiceWithLanguage("en-US") ?: return
        val u = AVSpeechUtterance.speechUtteranceWithString(".")
        u.voice = voice
        u.volume = 0f
        synthesizer.speakUtterance(u)
    }

    override suspend fun speak(
        text: String,
        languageTag: String,
        volume: Float,
        rate: Float,
        pitch: Float
    ): Boolean {
        return try {
            val voice = AVSpeechSynthesisVoice.voiceWithLanguage(languageTag) ?: return false
            val utterance = AVSpeechUtterance.speechUtteranceWithString(text)
            utterance.voice = voice
            utterance.rate = AVSpeechUtteranceDefaultSpeechRate * rate
            utterance.pitchMultiplier = pitch
            utterance.volume = volume.coerceIn(0f, 1f)
            // Oldingi gap (yoki navbatdagi) bo'lsa darhol to'xtat: aks holda navbatga tushib, qo'shilib ketadi.
            if (synthesizer.speaking) synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
            synthesizer.speakUtterance(utterance)
            // Birinchi gapda ovoz yuklanishi 120ms dan uzoq bo'lishi mumkin: "speaking" true bo'lguncha kutamiz,
            // aks holda darhol "tugadi" deb qaytib, keyingi ovoz uni kesib qo'yardi.
            var waited = 0L
            while (!synthesizer.speaking && waited < START_WAIT_MS) {
                delay(POLL_MS)
                waited += POLL_MS
            }
            waited = 0L
            while (synthesizer.speaking && waited < MAX_WAIT_MS) {
                delay(POLL_MS)
                waited += POLL_MS
            }
            true
        } catch (e: kotlinx.coroutines.CancellationException) {
            synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
            throw e
        } catch (_: Throwable) {
            false
        }
    }

    override fun stop() {
        // Hali yaratilmagan bo'lsa (hech narsa aytilmagan) yaratib o'tirmaymiz.
        if (!synthLazy.isInitialized()) return
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }

    override fun release() = stop()

    private companion object {
        const val START_WAIT_MS = 1500L
        const val POLL_MS = 50L
        const val MAX_WAIT_MS = 6000L
    }
}

actual fun createTtsEngine(): TtsEngine = IosTtsEngine()
