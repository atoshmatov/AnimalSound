package uz.kidsbase.animalsound.feature.home

import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory

data class HomeItem(val animal: Animal)

data class HomeState(
    val items: List<HomeItem> = emptyList(),
    val language: AppLanguage = AppLanguage.Default,
    /** Katalogda hayvoni bor toifalar. */
    val categories: List<AnimalCategory> = emptyList(),
    /** Tanlangan toifa; null = "Hammasi". */
    val category: AnimalCategory? = null,
) {
    /** Tanlangan toifadagi hayvonlar (UI crossfade uchun toifa bo'yicha ham filtrlaydi: [itemsOf]). */
    fun itemsOf(category: AnimalCategory?): List<HomeItem> =
        if (category == null) items else items.filter { it.animal.category == category }
}

sealed interface HomeIntent {
    data class AnimalClicked(val id: String) : HomeIntent
    data class SelectCategory(val category: AnimalCategory?) : HomeIntent
}

sealed interface HomeEffect {
    /** [categoryId]: Home da tanlangan toifa ("" = hammasi): hayvon ekranida keyingi/oldingi shu toifa ichida aylanadi. */
    data class OpenAnimal(val id: String, val categoryId: String) : HomeEffect
}
