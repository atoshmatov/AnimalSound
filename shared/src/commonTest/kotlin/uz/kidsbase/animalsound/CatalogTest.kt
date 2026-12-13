package uz.kidsbase.animalsound

import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.feature.animals.data.AnimalRepositoryImpl
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory
import uz.kidsbase.animalsound.feature.animals.domain.GenerateQuizQuestion
import uz.kidsbase.animalsound.feature.animals.domain.QuizKind
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogTest {
    private val repo = AnimalRepositoryImpl()
    private val all = repo.all()

    @Test
    fun emojisAreUniquePerAnimal() {
        fun norm(e: String) = e.replace("\uFE0F", "")
        val dup = all.groupBy { norm(it.emoji) }.filterValues { it.size > 1 }
        assertTrue(
            dup.isEmpty(),
            "Bir xil emoji bir nechta hayvonda: " + dup.entries.joinToString("; ") { (e, a) -> "$e -> ${a.map { it.id }}" } +
                    ". Har hayvonning o'z emojisi bo'lishi shart (docs/ANIMAL_IMAGES_TODO.md).",
        )
    }

    @Test
    fun idsAreUniqueAndBlankFree() {
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertTrue(all.all { it.id.isNotBlank() && it.id == it.id.lowercase() && ' ' !in it.id })
    }

    @Test
    fun everyAnimalHasEmojiNamesAndCategory() {
        assertTrue(all.all { it.emoji.isNotBlank() })
        AppLanguage.entries.forEach { lang ->
            assertTrue(all.all {
                it.names.forLanguage(lang).isNotBlank()
            })
        }
        assertTrue(all.all { it.category in AnimalCategory.entries })
        assertTrue(all.all { it.hasNameAudio })
    }

    @Test
    fun catalogIsBigEnoughAndCoversAllCategories() {
        assertTrue(all.size >= 100, "catalog size ${all.size}")
        assertEquals(AnimalCategory.entries.toSet(), repo.categories().toSet())
        assertEquals(all.size, repo.countByCategory().values.sum())
    }

    @Test
    fun uzNamesUseModifierApostropheNotAscii() {
        assertTrue(all.none { '\'' in it.names.uz }, "ASCII apostrophe in uz name")
        AnimalCategory.entries.forEach { assertFalse('\'' in it.names.uz) }
        assertTrue(all.any { it.names.uz.contains('ʻ') })
    }

    @Test
    fun categoryMetadataIsComplete() {
        assertEquals(AnimalCategory.entries.size, AnimalCategory.entries.map { it.id }.toSet().size)
        assertTrue(AnimalCategory.entries.all { it.emoji.isNotBlank() && it.colorToken.isNotBlank() && it.colorArgb != 0L })
        assertEquals(AnimalCategory.FARM, AnimalCategory.fromId("farm"))
        assertNull(AnimalCategory.fromId("nope"))
    }

    @Test
    fun byCategoryFiltersAndNullMeansMixed() {
        assertEquals(all, repo.byCategory(null))
        assertTrue(
            repo.byCategory(AnimalCategory.BIRDS).all { it.category == AnimalCategory.BIRDS })
    }

    @Test
    fun soundQuizUsesOnlyAnimalsWithSound() {
        val gen = GenerateQuizQuestion(repo)
        repeat(50) { seed ->
            val q = assertNotNull(
                gen(
                    category = null,
                    previousTargetId = null,
                    random = Random(seed)
                )
            )
            assertTrue(q.target.hasSound)
            assertEquals(3, q.options.map { it.id }.toSet().size)
            assertTrue(q.options.any { it.id == q.target.id })
        }
    }

    @Test
    fun nameQuizMayUseSoundlessAnimals() {
        val gen = GenerateQuizQuestion(repo)
        val targets = (0 until 300).mapNotNull {
            gen(
                category = null,
                previousTargetId = null,
                random = Random(it),
                kind = QuizKind.NAME
            )?.target
        }
        assertTrue(targets.isNotEmpty())
        if (all.any { !it.hasSound }) assertTrue(targets.any { !it.hasSound })
    }

    @Test
    fun categoryQuizStaysInCategory() {
        val gen = GenerateQuizQuestion(repo)
        val cat = repo.categories()
            .first { c -> repo.byCategory(c).count { it.hasSound } >= 3 }
        repeat(30) { seed ->
            val q = assertNotNull(
                gen(
                    category = cat,
                    previousTargetId = null,
                    random = Random(seed)
                )
            )
            assertEquals(cat, q.target.category)
            assertTrue(q.options.all { it.category == cat })
        }
    }

    @Test
    fun everyCategoryIsPlayableInQuiz() {
        // Ilova to'liq bepul: har bir toifa (shu jumladan avvalgi "pullik"lar) quiz'da o'z hayvonlari bilan ishlaydi.
        val gen = GenerateQuizQuestion(repo)
        for (cat in repo.categories()) {
            val q = assertNotNull(gen(category = cat, previousTargetId = null, random = Random(1), kind = QuizKind.NAME))
            if (repo.byCategory(cat).size >= GenerateQuizQuestion.OPTIONS) assertEquals(cat, q.target.category)
        }
    }

    @Test
    fun quizAvoidsRepeatingPreviousTarget() {
        val gen = GenerateQuizQuestion(repo)
        val prev = all.first { it.hasSound }.id
        repeat(40) { seed ->
            val q = assertNotNull(
                gen(
                    category = null,
                    previousTargetId = prev,
                    random = Random(seed)
                )
            )
            assertTrue(q.target.id != prev)
        }
    }
}

class QuizUniqueImageTest {
    private val repo = AnimalRepositoryImpl()

    @Test
    fun optionsNeverShareEmojiAndContainTarget() {
        val gen = GenerateQuizQuestion(repo)
        val rnd = Random(42)
        for (kind in QuizKind.entries) repeat(600) {
            val q = gen(
                category = null,
                previousTargetId = null,
                random = rnd,
                kind = kind
            )!!
            assertTrue(q.target in q.options)
            assertEquals(
                q.options.size,
                q.options.map { it.emoji }.toSet().size,
                "dup emoji in ${q.options.map { it.id }}"
            )
            assertEquals(q.options.size, q.options.map { it.imageKey }.toSet().size)
            assertEquals(GenerateQuizQuestion.OPTIONS, q.options.size)
        }
    }

    @Test
    fun birdCategoryStillUniqueEmoji() {
        val gen = GenerateQuizQuestion(repo)
        val rnd = Random(7)
        repeat(300) {
            val q = gen(
                category = AnimalCategory.entries.first(),
                previousTargetId = null,
                random = rnd
            )!!
            assertEquals(q.options.size, q.options.map { it.emoji }.toSet().size)
        }
    }
}
