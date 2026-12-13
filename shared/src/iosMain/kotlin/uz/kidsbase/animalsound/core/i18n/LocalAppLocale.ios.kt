package uz.kidsbase.animalsound.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSUserDefaults

private val LocalTag = staticCompositionLocalOf { "" }

actual object LocalAppLocale {
    @Composable
    actual infix fun provides(tag: String): ProvidedValue<*> {
        // Compose resources iOS'da NSLocale.preferredLanguages (AppleLanguages) dan o'qiydi.
        NSUserDefaults.standardUserDefaults.setObject(listOf(tag), forKey = "AppleLanguages")
        return LocalTag.provides(tag)
    }
}
