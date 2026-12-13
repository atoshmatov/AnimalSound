package uz.kidsbase.animalsound.feature.home

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.kidsbase.animalsound.core.mvi.MviViewModel
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.feature.animals.domain.AnimalRepository

class HomeViewModel(
    private val repository: AnimalRepository,
    private val settings: AppSettings,
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    /** Kirish animatsiyasi o'ynab bo'lgan kartochkalar (UI-only, recomposition talab qilmaydi). */
    val appearedCards: MutableSet<String> = mutableSetOf()

    init {
        viewModelScope.launch {
            settings.language.collect { language ->
                setState {
                    copy(
                        items = repository.all().map(::HomeItem),
                        language = language,
                        categories = repository.categories(),
                    )
                }
            }
        }
    }

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.AnimalClicked -> {
                val item = currentState.items.firstOrNull { it.animal.id == intent.id } ?: return
                sendEffect(HomeEffect.OpenAnimal(item.animal.id, currentState.category?.id.orEmpty()))
            }
            is HomeIntent.SelectCategory -> {
                setState { copy(category = intent.category) }
            }
        }
    }
}
