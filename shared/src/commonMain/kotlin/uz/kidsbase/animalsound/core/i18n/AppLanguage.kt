package uz.kidsbase.animalsound.core.i18n

/** Ilova tillari. `nativeName` tilning o'z nomida (tarjima qilinmaydi). */
enum class AppLanguage(val tag: String, val nativeName: String, val flag: String) {
    UZ("uz", "O'zbekcha", "🇺🇿"),
    RU("ru", "Русский", "🇷🇺"),
    EN("en", "English", "🇬🇧");

    companion object {
        val Default = UZ
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: Default
    }
}
