package uz.kidsbase.animalsound.core.storage

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.kidsbase.animalsound.core.audio.AudioMode
import uz.kidsbase.animalsound.core.i18n.AppLanguage

/** Lokal sozlamalar (til, ovoz, yulduzchalar). multiplatform-settings ustida. */
class AppSettings(private val settings: Settings) {
    private val _language =
        MutableStateFlow(AppLanguage.fromTag(settings.getStringOrNull(KEY_LANGUAGE)))
    private val _volume = MutableStateFlow(settings.getFloat(KEY_VOLUME, DEFAULT_VOLUME))
    private val _audioMode =
        MutableStateFlow(AudioMode.fromKey(settings.getStringOrNull(KEY_AUDIO_MODE)))
    private val _stars = MutableStateFlow(settings.getInt(KEY_STARS, 0))

    val language: StateFlow<AppLanguage> = _language.asStateFlow()
    val volume: StateFlow<Float> = _volume.asStateFlow()
    val audioMode: StateFlow<AudioMode> = _audioMode.asStateFlow()
    val stars: StateFlow<Int> = _stars.asStateFlow()

    fun setLanguage(value: AppLanguage) {
        settings.putString(KEY_LANGUAGE, value.tag)
        _language.value = value
    }

    fun setVolume(value: Float) {
        val v = value.coerceIn(0f, 1f)
        settings.putFloat(KEY_VOLUME, v)
        _volume.value = v
    }

    fun setAudioMode(value: AudioMode) {
        settings.putString(KEY_AUDIO_MODE, value.key)
        _audioMode.value = value
    }

    fun addStar() {
        val next = _stars.value + 1
        settings.putInt(KEY_STARS, next)
        _stars.value = next
    }

    private companion object {
        const val KEY_LANGUAGE = "language"
        const val KEY_VOLUME = "volume"
        const val KEY_STARS = "stars"
        const val KEY_AUDIO_MODE = "audio_mode"
        const val DEFAULT_VOLUME = 0.8f
    }
}
