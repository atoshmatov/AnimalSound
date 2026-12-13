package uz.kidsbase.animalsound.feature.quiz

import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory
import uz.kidsbase.animalsound.feature.animals.domain.QuizKind

data class QuizState(
    val target: Animal? = null,
    val options: List<Animal> = emptyList(),
    val wrongIds: Set<String> = emptySet(),
    val solved: Boolean = false,
    val stars: Int = 0,
    /** Tanlangan raund uchun tovush yo'q (jim fallback) bo'lsa true. */
    val silent: Boolean = false,
    val language: AppLanguage = AppLanguage.Default,
    /** Tanlangan toifa; null = aralash. */
    val category: AnimalCategory? = null,
    /** SOUND (standart) yoki NAME (nom ovoz bilan aytiladi). */
    val kind: QuizKind = QuizKind.SOUND,
    /** Tanlash uchun toifalar (katalogda hayvoni bor). */
    val categories: List<AnimalCategory> = emptyList(),
)

sealed interface QuizIntent {
    data object Replay : QuizIntent
    data class Pick(val id: String) : QuizIntent
    data object NextRound : QuizIntent

    /** Toifani tanlash (null = aralash) va yangi raundni boshlash. */
    data class SelectKind(val kind: QuizKind) : QuizIntent
    data class SelectCategory(val category: AnimalCategory?) : QuizIntent
}

sealed interface QuizEffect
