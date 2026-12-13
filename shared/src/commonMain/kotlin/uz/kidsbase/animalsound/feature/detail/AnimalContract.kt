package uz.kidsbase.animalsound.feature.detail

import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.feature.animals.domain.Animal

data class AnimalState(
    val animal: Animal? = null,
    /** Har bosilganda oshadi: UI animatsiyani shu bo'yicha ishga tushiradi. */
    val tapCount: Int = 0,
    val hasPrev: Boolean = false,
    val hasNext: Boolean = false,
    val language: AppLanguage = AppLanguage.Default,
)

sealed interface AnimalIntent {
    data object Tap : AnimalIntent

    /** Faqat hayvon tovushi (tugma). */
    data object PlaySound : AnimalIntent

    /** Faqat nom (tugma). */
    data object PlayName : AnimalIntent

    /** Ekran yopilganda: hamma ovozni to'xtat. */
    data object Stop : AnimalIntent
    data object Next : AnimalIntent
    data object Prev : AnimalIntent
}

sealed interface AnimalEffect
