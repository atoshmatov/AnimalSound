package uz.kidsbase.animalsound.feature.detail

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.kidsbase.animalsound.core.audio.NameSpeaker
import uz.kidsbase.animalsound.core.audio.SoundPlayer
import uz.kidsbase.animalsound.core.mvi.MviViewModel
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory
import uz.kidsbase.animalsound.feature.animals.domain.AnimalRepository

class AnimalViewModel(
    animalId: String,
    /** Home da tanlangan toifa id si ("" = hammasi): keyingi/oldingi shu toifa ichida. */
    categoryId: String,
    private val repository: AnimalRepository,
    private val settings: AppSettings,
    private val player: SoundPlayer,
    private val speaker: NameSpeaker,
) : MviViewModel<AnimalState, AnimalIntent, AnimalEffect>(AnimalState()) {

    /** Hayvonlar ketma-ketligi: prev/next shu bo'yicha. */
    private val playlist: List<Animal> = repository.all().let { list ->
        val cat = AnimalCategory.fromId(categoryId.ifEmpty { null })
        // Ochilgan hayvon toifada bo'lmasa (masalan chuqur havola) hammasi bo'yicha aylanadi.
        val inCat = if (cat == null) list else list.filter { it.category == cat }
        if (inCat.any { it.id == animalId }) inCat else list
    }
    private var index: Int = 0
    private var showJob: Job? = null

    init {
        index = playlist.indexOfFirst { it.id == animalId }.coerceAtLeast(0)
        // Birinchi kirishda ovoz/halqa/sakrash kirish animatsiyasi tugagach boshlanadi (main thread band bo'lmasin).
        show(autoPlay = true, enterDelayMs = ENTER_SETTLE_MS)
    }

    override fun onIntent(intent: AnimalIntent) {
        when (intent) {
            AnimalIntent.Tap -> {
                currentState.animal?.let { speaker.playNameThenSound(it, settings.language.value) }
                setState { copy(tapCount = tapCount + 1) }
            }

            AnimalIntent.PlaySound -> currentState.animal?.let { speaker.speakSound(it) }
            AnimalIntent.PlayName -> currentState.animal?.let {
                speaker.speakName(
                    it,
                    settings.language.value
                )
            }

            AnimalIntent.Stop -> silence()
            AnimalIntent.Next -> move(+1)
            AnimalIntent.Prev -> move(-1)
        }
    }

    private fun move(step: Int) {
        val target = index + step
        if (target !in playlist.indices) return
        index = target
        show(autoPlay = true)
    }

    private fun show(autoPlay: Boolean, enterDelayMs: Long = 0L) {
        val animal = playlist.getOrNull(index) ?: return
        setState {
            copy(
                animal = animal,
                hasPrev = index > 0,
                hasNext = index < playlist.lastIndex,
                language = settings.language.value,
                tapCount = tapCount + if (autoPlay && enterDelayMs == 0L) 1 else 0,
            )
        }
        // Tez almashtirishda eski preload/ijro yangisidan keyin ishga tushib qolmasin.
        showJob?.cancel()
        speaker.stop()
        showJob = viewModelScope.launch {
            player.preload(listOf(animal.soundPath))
            if (!autoPlay) return@launch
            if (enterDelayMs > 0) {
                delay(enterDelayMs)
                // Halqa/zarracha/sakrash (tapCount) ham animatsiya tugagach.
                setState { copy(tapCount = tapCount + 1) }
            }
            speaker.playNameThenSound(animal, settings.language.value)
        }
    }

    private fun silence() {
        showJob?.cancel()
        speaker.stop()
        player.stopAll()
    }

    override fun onCleared() = silence()

    private companion object {
        /** Navigatsiya slide animatsiyasi (460ms) tugashini kutish. */
        const val ENTER_SETTLE_MS = 480L
    }
}
