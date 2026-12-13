package uz.kidsbase.animalsound.feature.animals.domain

/**
 * Hayvonlar toifasi. Barcha toifalar bepul (ilova to'liq bepul).
 *
 * @property id barqaror kalit (saqlash/analitika uchun; o'zgartirmang).
 * @property colorToken semantik rang nomi (UI keyin o'z palitrasiga bog'laydi, core/ui ga bog'liq emas).
 * @property colorArgb UI tokenni topolmasa ishlatadigan zaxira rang (0xAARRGGBB).
 */
enum class AnimalCategory(
    val id: String,
    val names: AnimalNames,
    val emoji: String,
    val colorToken: String,
    val colorArgb: Long,
) {
    FARM("farm", AnimalNames("Ferma", "Ферма", "Farm"), "🚜", "category_farm", 0xFFFFB74D),
    PETS(
        "pets",
        AnimalNames("Uy hayvonlari", "Домашние питомцы", "Pets"),
        "🏠",
        "category_pets",
        0xFFF48FB1
    ),
    FOREST(
        "forest",
        AnimalNames("Oʻrmon", "Лес", "Forest"),
        "🌲",
        "category_forest",
        0xFF81C784
    ),
    SAVANNA(
        "savanna",
        AnimalNames("Savanna", "Саванна", "Savanna"),
        "🌍",
        "category_savanna",
        0xFFFFD54F
    ),
    BIRDS(
        "birds",
        AnimalNames("Qushlar", "Птицы", "Birds"),
        "🐦",
        "category_birds",
        0xFF4FC3F7
    ),
    WATER(
        "water",
        AnimalNames("Suv hayvonlari", "Водные животные", "Water animals"),
        "🌊",
        "category_water",
        0xFF64B5F6
    ),
    INSECTS(
        "insects",
        AnimalNames("Hasharotlar", "Насекомые", "Insects"),
        "🐞",
        "category_insects",
        0xFFAED581
    ),
    REPTILES(
        "reptiles",
        AnimalNames("Sudralib yuruvchilar", "Рептилии", "Reptiles"),
        "🦎",
        "category_reptiles",
        0xFFA1887F
    ),
    POLAR(
        "polar",
        AnimalNames("Sovuq oʻlkalar", "Холодные края", "Polar"),
        "❄️",
        "category_polar",
        0xFF90CAF9
    ),
    TROPICAL(
        "tropical",
        AnimalNames("Tropik", "Тропики", "Tropical"),
        "🌴",
        "category_tropical",
        0xFFFF8A65
    );

    companion object {
        fun fromId(id: String?): AnimalCategory? = entries.firstOrNull { it.id == id }
    }
}
