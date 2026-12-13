package uz.kidsbase.animalsound.feature.settings

import uz.kidsbase.animalsound.core.audio.AudioMode
import uz.kidsbase.animalsound.core.i18n.AppLanguage

data class SettingsState(
    val language: AppLanguage = AppLanguage.Default,
    val volume: Float = 0.8f,
    val audioMode: AudioMode = AudioMode.Default,
)

sealed interface SettingsIntent {
    data class SetLanguage(val language: AppLanguage) : SettingsIntent
    data class SetVolume(val volume: Float) : SettingsIntent
    data class SetAudioMode(val mode: AudioMode) : SettingsIntent
}

/** Hozircha bir martalik effektlar yo'q. */
sealed interface SettingsEffect
