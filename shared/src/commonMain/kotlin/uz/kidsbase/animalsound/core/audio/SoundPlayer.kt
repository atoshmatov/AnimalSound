package uz.kidsbase.animalsound.core.audio

/**
 * Qisqa ovozlarni preload qilib ijro etuvchi platforma player.
 * Yo'l: composeResources/files ichidagi nisbiy yo'l, masalan "files/animals/cat.mp3".
 * Fayl topilmasa yoki xato bo'lsa JIM ishlaydi (crash yo'q).
 */
interface SoundPlayer {
    /** 0f..1f */
    var volume: Float

    suspend fun preload(paths: List<String>)

    fun play(path: String)

    /**
     * Ijro etadi va tugaguncha kutadi. Fayl yo'q/xato bo'lsa darhol false (jim). Bekor qilinsa [stopAll] chaqiring.
     * Standart: ijro etmaydi (false).
     */
    suspend fun playAndAwait(path: String): Boolean = false

    /**
     * Ilova ishga tushganda (Splash paytida) bir marta chaqiriladi: platforma audio stack'ini oldindan isitadi,
     * shunda birinchi haqiqiy ijro (hayvon ekraniga kirish) main thread'ni qotirmaydi. BLOKLAYDI: Default'dan chaqiring.
     */
    fun warmUp() {}

    fun stopAll()

    fun release()
}

expect fun createSoundPlayer(): SoundPlayer
