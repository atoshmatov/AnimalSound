package uz.kidsbase.animalsound

import android.app.Application
import org.koin.android.ext.koin.androidContext
import uz.kidsbase.animalsound.di.initKoin

class AnimalSoundApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@AnimalSoundApp) }
    }
}
