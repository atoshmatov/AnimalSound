package uz.kidsbase.animalsound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import org.koin.compose.koinInject
import uz.kidsbase.animalsound.core.i18n.LocalAppLocale
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.core.ui.KidsTheme
import uz.kidsbase.animalsound.navigation.AppNavHost

@Composable
fun App() {
    val settings: AppSettings = koinInject()
    val language by settings.language.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    KidsTheme {
        CompositionLocalProvider(LocalAppLocale provides language.tag) {
            // NavHost key ostida EMAS (back stack saqlanadi); har ekran ichida key(language) bor.
            AppNavHost(navController, language)
        }
    }
}
