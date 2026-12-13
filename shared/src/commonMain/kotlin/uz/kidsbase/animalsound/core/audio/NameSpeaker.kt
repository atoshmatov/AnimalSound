package uz.kidsbase.animalsound.core.audio

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.feature.animals.domain.Animal

/**
 * Hayvon nomi va tovushini ketma-ket eshittiradi. Bir vaqtda faqat bitta ketma-ketlik ishlaydi:
 * yangi chaqiruv oldingisini to'xtatadi (aralashmaydi).
 *
 * Nom manbasi: 1) files/names/<til>/<id>.mp3 (bor bo'lsa), 2) qurilma TTS, 3) jim.
 */
class NameSpeaker(
    private val player: SoundPlayer,
    private val tts: TtsEngine,
    private val settings: AppSettings,
    // Main: player/TTS holati bitta thread'da o'zgaradi (iOS AVAudioPlayer/AVSpeechSynthesizer uchun muhim).
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
) {
    /** Oxirgi ketma-ketlik. stop() dan keyin ham saqlanadi: yangisi uning finally bloklari tugashini kutadi. */
    private var job: Job? = null

    /** Faqat nom. */
    fun speakName(animal: Animal, language: AppLanguage = settings.language.value): Job =
        launchExclusive { sayName(animal, language) }

    /** Faqat hayvon tovushi (tovush yo'q bo'lsa jim). */
    fun speakSound(animal: Animal): Job = launchExclusive {
        if (animal.hasSound) player.playAndAwait(animal.soundPath)
    }

    /** Rejimga ko'ra: nom -> tovush / faqat nom / faqat tovush. Tovushsiz hayvon bo'lsa faqat nom. */
    fun playNameThenSound(
        animal: Animal,
        language: AppLanguage = settings.language.value,
        mode: AudioMode = settings.audioMode.value,
    ): Job = launchExclusive {
        val name = mode != AudioMode.SOUND_ONLY
        val sound = mode != AudioMode.NAME_ONLY && animal.hasSound
        if (name) sayName(animal, language)
        if (sound) player.playAndAwait(animal.soundPath)
        // SOUND_ONLY, lekin tovush yo'q: hech bo'lmasa nomni ayt.
        if (!name && !sound) sayName(animal, language)
    }

    /** Quiz: "X ni top!" savolini ovoz bilan aytish. Hozircha shunchaki nom. */
    fun promptByVoice(animal: Animal, language: AppLanguage = settings.language.value): Job =
        speakName(animal, language)

    /** Audio/TTS'ni background'da isitadi (Splash paytida chaqiriladi); main thread'ni band qilmaydi. */
    fun warmUp() {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            runCatching { player.warmUp() }
            runCatching { tts.warmUp() }
        }
    }

    fun stop() {
        job?.cancel()
        silence()
    }

    fun release() {
        stop()
        tts.release()
    }

    private fun launchExclusive(block: suspend () -> Unit): Job {
        val previous = job
        previous?.cancel()
        silence()
        return scope.launch {
            // Eski ijro to'liq tugasin (uning finally/stop chaqiruvlari yangi ovozni kesib qo'ymasin).
            previous?.join()
            silence()
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                silence()
                throw e
            } catch (_: Throwable) {
                // jim fallback
            }
        }.also { job = it }
    }

    private fun silence() {
        player.stopAll()
        tts.stop()
    }

    private val workingTag = HashMap<AppLanguage, String>()

    private suspend fun sayName(animal: Animal, language: AppLanguage) {
        if (player.playAndAwait(animal.nameAudioPath(language))) return
        val name = animal.names.forLanguage(language)
        val candidates = TtsFallback.candidates(language).let { list ->
            workingTag[language]?.let { w -> listOf(w) + list.filter { it != w } } ?: list
        }
        for (tag in candidates) {
            val text =
                if (language == AppLanguage.UZ && !tag.startsWith("uz")) TtsFallback.asciiUz(name) else name
            if (tts.speak(text, tag, settings.volume.value)) {
                workingTag[language] = tag
                return
            }
        }
    }
}

/**
 * TTS tillari ustuvorligi. Ko'p qurilmalarda o'zbek TTS yo'q: lotin yozuvli nomni eng yaxshi o'qiy oladigan
 * til tanlanadi (turk tili lotin o'zbekchaga fonetik eng yaqin), keyin en, ru.
 */
object TtsFallback {
    fun candidates(language: AppLanguage): List<String> = when (language) {
        AppLanguage.UZ -> listOf("uz-UZ", "tr-TR", "en-US", "ru-RU")
        AppLanguage.RU -> listOf("ru-RU", "en-US")
        AppLanguage.EN -> listOf("en-US")
    }

    /** o'zbek lotin: oʻ/gʻ belgilari (U+02BB, U+02BC) boshqa TTS tillarida o'qilmasligi mumkin. */
    fun asciiUz(text: String): String =
        text.replace("\u02BB", "").replace("\u02BC", "").replace("\u2019", "")
}
