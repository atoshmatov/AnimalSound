package uz.kidsbase.animalsound.feature.animals.domain

interface AnimalRepository {
    /** Faqat tovushi bor (UI da ko'rinadigan) hayvonlar, toifa tartibida. */
    fun all(): List<Animal>
    fun byId(id: String): Animal?

    /** Tovushi hali topilmagan hayvonlar (UI da ko'rinmaydi; docs/SOUNDS_TODO.md). */
    fun pending(): List<Animal> = emptyList()

    /** Katalogda hayvoni bor toifalar (enum tartibida). */
    fun categories(): List<AnimalCategory> {
        val present = all().map { it.category }.toSet()
        return AnimalCategory.entries.filter { it in present }
    }

    /** [category] == null bo'lsa hammasi ("aralash"). */
    fun byCategory(category: AnimalCategory?): List<Animal> =
        if (category == null) all() else all().filter { it.category == category }

    fun countByCategory(): Map<AnimalCategory, Int> = all().groupingBy { it.category }.eachCount()
}
