package uz.kidsbase.animalsound.di

import com.russhwolf.settings.Settings
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import uz.kidsbase.animalsound.core.audio.NameSpeaker
import uz.kidsbase.animalsound.core.audio.SoundPlayer
import uz.kidsbase.animalsound.core.audio.createSoundPlayer
import uz.kidsbase.animalsound.core.audio.createTtsEngine
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.feature.animals.data.AnimalRepositoryImpl
import uz.kidsbase.animalsound.feature.animals.domain.AnimalRepository
import uz.kidsbase.animalsound.feature.detail.AnimalViewModel
import uz.kidsbase.animalsound.feature.home.HomeViewModel
import uz.kidsbase.animalsound.feature.quiz.QuizViewModel
import uz.kidsbase.animalsound.feature.settings.SettingsViewModel

val appModule: Module = module {
    single<Settings> { Settings() }
    single { AppSettings(get()) }
    single<SoundPlayer> { createSoundPlayer().also { it.volume = get<AppSettings>().volume.value } }
    single { NameSpeaker(get(), createTtsEngine(), get()) }
    single<AnimalRepository> { AnimalRepositoryImpl() }

    viewModel { HomeViewModel(get(), get()) }
    viewModel { params ->
        AnimalViewModel(
            params.get<String>(0),
            params.get<String>(1),
            get(),
            get(),
            get(),
            get()
        )
    }
    viewModel { QuizViewModel(get(), get(), get(), speaker = get()) }
    viewModel { SettingsViewModel(get(), get()) }
}

/** Android: Application.onCreate (androidContext bilan), iOS: MainViewController ichida. */
fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(appModule)
    }
}
