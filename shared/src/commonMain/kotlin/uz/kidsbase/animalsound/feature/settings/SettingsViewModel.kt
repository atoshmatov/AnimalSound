package uz.kidsbase.animalsound.feature.settings

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import uz.kidsbase.animalsound.core.audio.SoundPlayer
import uz.kidsbase.animalsound.core.mvi.MviViewModel
import uz.kidsbase.animalsound.core.storage.AppSettings

class SettingsViewModel(
    private val settings: AppSettings,
    private val player: SoundPlayer,
) : MviViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState()) {

    init {
        viewModelScope.launch {
            combine(
                settings.language,
                settings.volume,
                settings.audioMode
            ) { l, v, m -> SettingsState(l, v, m) }
                .collect { s -> setState { s } }
        }
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SetLanguage -> settings.setLanguage(intent.language)
            is SettingsIntent.SetVolume -> {
                settings.setVolume(intent.volume)
                player.volume = settings.volume.value
            }

            is SettingsIntent.SetAudioMode -> settings.setAudioMode(intent.mode)
        }
    }
}
