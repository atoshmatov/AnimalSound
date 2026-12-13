package uz.kidsbase.animalsound.core.audio

/**
 * Qurilma TTS (Android TextToSpeech / iOS AVSpeechSynthesizer). Til qurilmada yo'q bo'lsa crash bo'lmaydi: false qaytadi.
 */
interface TtsEngine {
    /** Aytib bo'lguncha kutadi. Aytilgan bo'lsa true; til/dvigatel yo'q bo'lsa false (jim). */
    suspend fun speak(
        text: String,
        languageTag: String /* BCP-47: uz-UZ, ru-RU, en-US, tr-TR */,
        volume: Float,
        rate: Float = DEFAULT_RATE,
        pitch: Float = DEFAULT_PITCH
    ): Boolean

    /** [SoundPlayer.warmUp] kabi: TTS ovoz/dvigatelini oldindan yuklaydi. BLOKLAYDI: Default'dan chaqiring. */
    fun warmUp() {}

    fun stop()

    fun release()

    companion object {
        /** Bolalar uchun sekinroq (normal = 1.0). */
        const val DEFAULT_RATE = 0.8f

        /** Yumshoq (biroz yuqori emas, normal = 1.0). */
        const val DEFAULT_PITCH = 1.05f
    }
}

expect fun createTtsEngine(): TtsEngine
