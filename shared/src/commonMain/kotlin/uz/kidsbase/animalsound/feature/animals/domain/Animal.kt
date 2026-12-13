package uz.kidsbase.animalsound.feature.animals.domain

import uz.kidsbase.animalsound.core.i18n.AppLanguage

data class AnimalNames(val uz: String, val ru: String, val en: String) {
    fun forLanguage(language: AppLanguage): String = when (language) {
        AppLanguage.UZ -> uz
        AppLanguage.RU -> ru
        AppLanguage.EN -> en
    }
}

/**
 * Hayvon modeli.
 * @property imageKey rasm kaliti. Hozir emoji placeholder; keyin composeResources/drawable/animal_<id> ga o'tish mumkin
 * (qarang: feature/animals/ui/AnimalArt.kt).
 * @property soundPath composeResources/files ichidagi yo'l (fayl bo'lmasa jim fallback).
 * @property category toifa.
 * @property hasSound haqiqiy tovush fayli bundlega kiritilganmi. false bo'lsa hayvon nom-only rejimda ishlaydi.
 * @property hasNameAudio nomi ovoz bilan aytilishi mumkinmi (yozilgan fayl yoki qurilma TTS); doim true.
 */
data class Animal(
    val id: String,
    val names: AnimalNames,
    val emoji: String,
    val colorIndex: Int,
    val hasSound: Boolean = true,
    val category: AnimalCategory = AnimalCategory.FARM,
) {
    val soundPath: String get() = "files/animals/$id.mp3"
    val imageKey: String get() = "animal_$id"

    /** Nomning TTS orqali aytilishi mumkinligi (fayl bo'lmasa ham). */
    val hasNameAudio: Boolean get() = names.uz.isNotBlank()

    /** Yozilgan nom fayli yo'li (bo'lmasa TTS fallback). */
    fun nameAudioPath(language: AppLanguage): String = "files/names/${language.tag}/$id.mp3"
}
