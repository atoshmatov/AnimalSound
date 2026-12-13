package uz.kidsbase.animalsound.core.audio

/** Hayvon bosilganda nima eshittiriladi. Standart: faqat nom (NAME_ONLY). */
enum class AudioMode(val key: String) {
    NAME_AND_SOUND("name_and_sound"),
    NAME_ONLY("name_only"),
    SOUND_ONLY("sound_only");

    companion object {
        val Default = NAME_ONLY
        fun fromKey(key: String?): AudioMode = entries.firstOrNull { it.key == key } ?: Default
    }
}
