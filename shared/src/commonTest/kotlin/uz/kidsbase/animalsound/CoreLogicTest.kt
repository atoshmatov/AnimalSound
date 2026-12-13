package uz.kidsbase.animalsound

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import uz.kidsbase.animalsound.core.audio.SoundPlayer
import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.core.parental.GateChallenge
import uz.kidsbase.animalsound.core.storage.AppSettings
import uz.kidsbase.animalsound.feature.animals.data.AnimalRepositoryImpl
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory
import uz.kidsbase.animalsound.feature.home.HomeEffect
import uz.kidsbase.animalsound.feature.home.HomeIntent
import uz.kidsbase.animalsound.feature.home.HomeViewModel
import uz.kidsbase.animalsound.feature.quiz.QuizIntent
import uz.kidsbase.animalsound.feature.quiz.QuizViewModel
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class FakePlayer : SoundPlayer {
    override var volume = 1f
    val played = mutableListOf<String>()
    override suspend fun preload(paths: List<String>) = Unit
    override fun play(path: String) {
        played += path
    }

    override fun stopAll() = Unit
    override fun release() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class CoreLogicTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun settings() = AppSettings(MapSettings())

    @Test
    fun allAnimalsAreAvailableOnHome() {
        val repo = AnimalRepositoryImpl()
        val vm = HomeViewModel(repo, settings())
        assertTrue(repo.all().isNotEmpty())
        assertEquals(repo.all().map { it.id }, vm.state.value.items.map { it.animal.id })
        assertEquals(repo.categories(), vm.state.value.categories)
    }

    @Test
    fun homeClickOpensAnyAnimalAndAnyCategoryIsSelectable() = runTest {
        val repo = AnimalRepositoryImpl()
        val vm = HomeViewModel(repo, settings())
        val cat = repo.categories().last()
        vm.onIntent(HomeIntent.SelectCategory(cat))
        assertEquals(cat, vm.state.value.category)
        val animal = repo.byCategory(cat).first()
        vm.onIntent(HomeIntent.AnimalClicked(animal.id))
        assertEquals(HomeEffect.OpenAnimal(animal.id, cat.id), vm.effects.first())
    }

    @Test
    fun quizHasThreeDistinctOptionsIncludingTarget() {
        val vm = QuizViewModel(AnimalRepositoryImpl(), settings(), FakePlayer(), Random(1))
        repeat(20) {
            val st = vm.state.value
            assertEquals(3, st.options.map { it.id }.toSet().size)
            assertTrue(st.options.any { it.id == st.target?.id })
            vm.startRound()
        }
    }

    @Test
    fun quizCorrectAnswerGivesStarWrongDoesNot() {
        val s = settings()
        val player = FakePlayer()
        val vm = QuizViewModel(AnimalRepositoryImpl(), s, player, Random(2))
        assertTrue(player.played.isNotEmpty())
        val st = vm.state.value
        val wrong = st.options.first { it.id != st.target!!.id }
        vm.onIntent(QuizIntent.Pick(wrong.id))
        assertEquals(0, s.stars.value)
        assertFalse(vm.state.value.solved)
        vm.onIntent(QuizIntent.Pick(st.target!!.id))
        assertEquals(1, s.stars.value)
        assertTrue(vm.state.value.solved)
    }

    @Test
    fun settingsPersistAndLanguageFallback() {
        val map = MapSettings()
        AppSettings(map).apply { setLanguage(AppLanguage.RU); setVolume(5f) }
        val restored = AppSettings(map)
        assertEquals(AppLanguage.RU, restored.language.value)
        assertEquals(1f, restored.volume.value)
        assertEquals(AppLanguage.UZ, AppLanguage.fromTag("xx"))
    }

    @Test
    fun parentalGateChecksAnswer() {
        val c = GateChallenge(12, 15)
        assertTrue(c.isCorrect(" 27 "))
        assertFalse(c.isCorrect("26"))
        assertFalse(c.isCorrect(""))
    }
}
