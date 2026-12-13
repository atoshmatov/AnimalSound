package uz.kidsbase.animalsound.feature.quiz

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import uz.kidsbase.animalsound.core.audio.NameSpeaker
import uz.kidsbase.animalsound.core.audio.SoundPlayer
import uz.kidsbase.animalsound.core.mvi.MviViewModel
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.feature.animals.domain.AnimalRepository
import uz.kidsbase.animalsound.feature.animals.domain.GenerateQuizQuestion
import uz.kidsbase.animalsound.feature.animals.domain.QuizKind
import kotlin.random.Random

/** "Kim bu?": tovush eshittirilib 3 variantdan topish. To'g'ri javob = yulduzcha. */
class QuizViewModel(
    private val repository: AnimalRepository,
    private val settings: AppSettings,
    private val player: SoundPlayer,
    private val random: Random = Random.Default,
    private val speaker: NameSpeaker? = null,
) : MviViewModel<QuizState, QuizIntent, QuizEffect>(
    QuizState(
        stars = settings.stars.value,
        categories = repository.categories()
    )
) {

    private var promptJob: Job? = null
    private val generateQuestion = GenerateQuizQuestion(repository)

    init {
        startRound()
    }

    override fun onIntent(intent: QuizIntent) {
        when (intent) {
            QuizIntent.Replay -> currentState.target?.let { playPrompt(it) }
            is QuizIntent.Pick -> pick(intent.id)
            QuizIntent.NextRound -> startRound()
            is QuizIntent.SelectKind -> {
                setState { copy(kind = intent.kind) }
                startRound()
            }

            is QuizIntent.SelectCategory -> {
                setState { copy(category = intent.category) }
                startRound()
            }
        }
    }

    private fun pick(id: String) {
        val target = currentState.target ?: return
        if (currentState.solved) return
        if (id == target.id) {
            settings.addStar()
            setState { copy(solved = true, stars = settings.stars.value) }
        } else {
            setState { copy(wrongIds = wrongIds + id) }
        }
    }

    internal fun startRound() {
        val question = generateQuestion(
            category = currentState.category,
            kind = currentState.kind,
            previousTargetId = currentState.target?.id,
            random = random,
        ) ?: return
        val target = question.target
        val options = question.options
        setState {
            copy(
                target = target,
                options = options,
                wrongIds = emptySet(),
                solved = false,
                silent = currentState.kind == QuizKind.SOUND && !target.hasSound,
                language = settings.language.value,
                stars = settings.stars.value,
            )
        }
        promptJob?.cancel()
        speaker?.stop()
        promptJob = viewModelScope.launch {
            if (currentState.kind == QuizKind.SOUND) player.preload(listOf(target.soundPath))
            playPrompt(target)
        }
    }

    private fun playPrompt(target: uz.kidsbase.animalsound.feature.animals.domain.Animal) {
        if (currentState.kind == QuizKind.NAME && speaker != null) {
            speaker.promptByVoice(target, settings.language.value)
        } else {
            speaker?.stop()
            player.play(target.soundPath)
        }
    }

    override fun onCleared() {
        promptJob?.cancel()
        speaker?.stop()
        player.stopAll()
    }

}
