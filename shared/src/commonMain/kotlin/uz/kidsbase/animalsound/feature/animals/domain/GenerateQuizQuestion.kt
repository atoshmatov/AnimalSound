package uz.kidsbase.animalsound.feature.animals.domain

import kotlin.random.Random

/** SOUND: tovush eshittirilib topiladi (faqat hasSound). NAME: nom aytilib topiladi (hamma hayvon). */
enum class QuizKind { SOUND, NAME }

data class QuizQuestion(val target: Animal, val options: List<Animal>)

/**
 * Quiz savoli generatsiyasi (UI ga bog'liq emas).
 * [category] == null: aralash. Variantlar avval o'sha toifadan, yetmasa boshqa hayvonlardan to'ldiriladi.
 */
class GenerateQuizQuestion(private val repository: AnimalRepository) {

    operator fun invoke(
        category: AnimalCategory?,
        previousTargetId: String?,
        random: Random = Random.Default,
        optionCount: Int = OPTIONS,
        kind: QuizKind = QuizKind.SOUND,
    ): QuizQuestion? {
        val available =
            repository.all().filter { kind == QuizKind.NAME || it.hasSound }
        val inCategory =
            if (category == null) available else available.filter { it.category == category }
        val pool = if (inCategory.size >= optionCount) inCategory else available
        if (pool.isEmpty()) return null
        val target = pool.filter { it.id != previousTargetId }.ifEmpty { pool }.random(random)
        val sameGroup = pool.filter { it.id != target.id }.shuffled(random)
        val extra = available.filter { it.id != target.id && it !in sameGroup }.shuffled(random)
        // Bir xil rasmli (emoji/imageKey) ikki variant bo'lmasin: noyoblari olinadi, yetmasa bor noyoblari bilan.
        val seenEmoji = hashSetOf(target.emoji)
        val seenImage = hashSetOf(target.imageKey)
        val distractors = (sameGroup + extra)
            .filter { seenEmoji.add(it.emoji) && seenImage.add(it.imageKey) }
            .take(optionCount - 1)
        return QuizQuestion(target, (distractors + target).shuffled(random))
    }

    companion object {
        const val OPTIONS = 3
    }
}
