package uz.kidsbase.animalsound

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import uz.kidsbase.animalsound.core.audio.AudioMode
import uz.kidsbase.animalsound.core.audio.NameSpeaker
import uz.kidsbase.animalsound.core.audio.SoundPlayer
import uz.kidsbase.animalsound.core.audio.TtsEngine
import uz.kidsbase.animalsound.core.audio.TtsFallback
import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.domain.AnimalNames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class LogPlayer(private val existing: Set<String> = emptySet()) : SoundPlayer {
    override var volume = 1f
    val log = mutableListOf<String>()
    override suspend fun preload(paths: List<String>) = Unit
    override fun play(path: String) = Unit
    override suspend fun playAndAwait(path: String): Boolean {
        if (path !in existing) return false
        log += "file:$path"
        return true
    }

    override fun stopAll() = Unit
    override fun release() = Unit
}

private class FakeTts(private val supported: Set<String>) : TtsEngine {
    val spoken = mutableListOf<Pair<String, String>>()
    override suspend fun speak(
        text: String,
        languageTag: String,
        volume: Float,
        rate: Float,
        pitch: Float
    ): Boolean {
        if (languageTag !in supported) return false
        spoken += languageTag to text
        return true
    }

    override fun stop() = Unit
    override fun release() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class NameSpeakerTest {
    private val cat = Animal("cat", AnimalNames("Mushuk", "Кошка", "Cat"), "🐱", 0, hasSound = true)
    private val silentAnimal =
        Animal("qoy", AnimalNames("Qoʻy", "Овца", "Sheep"), "🐑", 1, hasSound = false)

    @Test
    fun defaultModeIsNameOnly() {
        assertEquals(AudioMode.NAME_ONLY, AudioMode.Default)
        assertEquals(AudioMode.NAME_ONLY, AppSettings(MapSettings()).audioMode.value)
    }

    @Test
    fun audioModePersists() {
        val map = MapSettings()
        AppSettings(map).setAudioMode(AudioMode.SOUND_ONLY)
        assertEquals(AudioMode.SOUND_ONLY, AppSettings(map).audioMode.value)
        assertEquals(AudioMode.Default, AudioMode.fromKey("garbage"))
    }

    @Test
    fun fallbackOrderForUzbekPrefersTurkishBeforeEnglish() {
        val c = TtsFallback.candidates(AppLanguage.UZ)
        assertEquals("uz-UZ", c.first())
        assertTrue(c.indexOf("tr-TR") < c.indexOf("en-US"))
        assertEquals("Qoy", TtsFallback.asciiUz("Qoʻy"))
    }

    @Test
    fun usesRecordedFileWhenPresent() = runTest {
        val player = LogPlayer(setOf(cat.nameAudioPath(AppLanguage.UZ)))
        val tts = FakeTts(setOf("uz-UZ"))
        val speaker = NameSpeaker(player, tts, AppSettings(MapSettings()), this)
        speaker.speakName(cat, AppLanguage.UZ).join()
        assertEquals(listOf("file:files/names/uz/cat.mp3"), player.log)
        assertTrue(tts.spoken.isEmpty())
    }

    @Test
    fun fallsBackToTurkishTtsAndStripsModifierLetters() = runTest {
        val tts = FakeTts(setOf("tr-TR"))
        val speaker = NameSpeaker(LogPlayer(), tts, AppSettings(MapSettings()), this)
        speaker.speakName(silentAnimal, AppLanguage.UZ).join()
        assertEquals(listOf("tr-TR" to "Qoy"), tts.spoken)
    }

    @Test
    fun silentWhenNoTtsLanguageAvailable() = runTest {
        val tts = FakeTts(emptySet())
        val speaker = NameSpeaker(LogPlayer(), tts, AppSettings(MapSettings()), this)
        speaker.speakName(cat, AppLanguage.UZ).join()
        assertTrue(tts.spoken.isEmpty())
    }

    @Test
    fun nameThenSoundOrderAndSoundlessAnimalOnlyName() = runTest {
        val player = LogPlayer(
            setOf(
                cat.nameAudioPath(AppLanguage.EN),
                cat.soundPath,
                silentAnimal.nameAudioPath(AppLanguage.EN)
            )
        )
        val speaker = NameSpeaker(player, FakeTts(emptySet()), AppSettings(MapSettings()), this)
        speaker.playNameThenSound(cat, AppLanguage.EN, AudioMode.NAME_AND_SOUND).join()
        assertEquals(
            listOf("file:files/names/en/cat.mp3", "file:files/animals/cat.mp3"),
            player.log
        )
        player.log.clear()
        speaker.playNameThenSound(silentAnimal, AppLanguage.EN, AudioMode.NAME_AND_SOUND).join()
        assertEquals(listOf("file:files/names/en/qoy.mp3"), player.log)
        player.log.clear()
        speaker.playNameThenSound(cat, AppLanguage.EN, AudioMode.SOUND_ONLY).join()
        assertEquals(listOf("file:files/animals/cat.mp3"), player.log)
        player.log.clear()
        speaker.playNameThenSound(cat, AppLanguage.EN, AudioMode.NAME_ONLY).join()
        assertEquals(listOf("file:files/names/en/cat.mp3"), player.log)
    }
}

/** Tez ketma-ket bosishni simulyatsiya: bir vaqtda faqat 1 ta ovoz faol. */
private class ExclusivePlayer : SoundPlayer {
    override var volume = 1f
    var active = 0
    var maxActive = 0
    val started = mutableListOf<String>()
    val finished = mutableListOf<String>()
    var stopAllCalls = 0
    override suspend fun preload(paths: List<String>) = Unit
    override fun play(path: String) = Unit
    override suspend fun playAndAwait(path: String): Boolean {
        active++; maxActive = maxOf(maxActive, active); started += path
        try {
            kotlinx.coroutines.delay(1000)
            finished += path
        } finally {
            active--
        }
        return true
    }

    override fun stopAll() {
        stopAllCalls++
    }

    override fun release() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class NameSpeakerExclusiveTest {
    private val cat = Animal("cat", AnimalNames("Mushuk", "Кошка", "Cat"), "🐱", 0, hasSound = true)
    private val dog = Animal("dog", AnimalNames("It", "Собака", "Dog"), "🐶", 1, hasSound = true)

    @Test
    fun secondCallStopsFirstAndOnlyOneActive() = runTest {
        val player = ExclusivePlayer()
        val speaker = NameSpeaker(player, FakeTts(emptySet()), AppSettings(MapSettings()), this)
        speaker.speakSound(cat)
        testScheduler.advanceTimeBy(100)
        val second = speaker.speakSound(dog)
        second.join()
        assertEquals(1, player.maxActive)
        assertEquals(listOf(cat.soundPath, dog.soundPath), player.started)
        assertEquals(listOf(dog.soundPath), player.finished) // cat to'xtatildi
        assertEquals(0, player.active)
    }

    @Test
    fun rapidTapsEndWithOnlyLast() = runTest {
        val player = ExclusivePlayer()
        val speaker = NameSpeaker(player, FakeTts(emptySet()), AppSettings(MapSettings()), this)
        var last: kotlinx.coroutines.Job? = null
        repeat(5) { i ->
            last = speaker.speakSound(if (i % 2 == 0) cat else dog)
            testScheduler.advanceTimeBy(50)
        }
        last!!.join()
        assertEquals(1, player.maxActive)
        assertEquals(1, player.finished.size)
        assertTrue(player.stopAllCalls >= 5)
    }

    @Test
    fun stopCancelsActive() = runTest {
        val player = ExclusivePlayer()
        val speaker = NameSpeaker(player, FakeTts(emptySet()), AppSettings(MapSettings()), this)
        val job = speaker.speakSound(cat)
        testScheduler.advanceTimeBy(100)
        speaker.stop()
        job.join()
        assertEquals(0, player.active)
        assertTrue(player.finished.isEmpty())
    }

    @Test
    fun soundlessAnimalSpeakSoundIsSilent() = runTest {
        val player = ExclusivePlayer()
        val mute = Animal("qoy", AnimalNames("Qoʻy", "Овца", "Sheep"), "🐑", 1, hasSound = false)
        NameSpeaker(player, FakeTts(emptySet()), AppSettings(MapSettings()), this).speakSound(mute)
            .join()
        assertTrue(player.started.isEmpty())
    }
}
