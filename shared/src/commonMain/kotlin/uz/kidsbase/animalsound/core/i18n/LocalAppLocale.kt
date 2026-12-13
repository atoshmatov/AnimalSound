package uz.kidsbase.animalsound.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue

/**
 * Ilova ichida tilni almashtirish (compose resources strings tanlangan tilda chiqadi).
 * Foydalanish: `CompositionLocalProvider(LocalAppLocale provides "uz") { key("uz") { ... } }`.
 */
expect object LocalAppLocale {
    @Composable
    infix fun provides(tag: String): ProvidedValue<*>
}
