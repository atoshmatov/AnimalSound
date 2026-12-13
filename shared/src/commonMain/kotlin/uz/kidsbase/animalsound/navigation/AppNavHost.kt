package uz.kidsbase.animalsound.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.feature.detail.AnimalScreen
import uz.kidsbase.animalsound.feature.home.HomeScreen
import uz.kidsbase.animalsound.feature.quiz.QuizScreen
import uz.kidsbase.animalsound.feature.settings.SettingsScreen
import uz.kidsbase.animalsound.feature.splash.SplashScreen

/**
 * Standart Navigation Compose: NavHost'ga hech qanday transition berilmagan — kutubxona default'lari ishlaydi.
 * - iOS: native UINavigationController'dek push/pop (slide + parallax + veil) va chap chetdan swipe-back,
 *   barmoq qaysi chetdan boshlaganini (swipeEdge) hisobga oladi.
 * - Android: standart fade va predictive back (scaleOut).
 * Splash NavHost'dan tashqarida (overlay), shuning uchun graph'da hech qanday transition override yo'q.
 *
 * Navigatsiya faqat joriy entry RESUMED bo'lganda bajariladi ([ifResumed]): ikki marta tez bosish yoki
 * animatsiya davomidagi bosish ikkinchi ekranni ochmaydi / back stack'ni bo'shatib qo'ymaydi.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    // Til o'zgarganda faqat ekran kontenti qayta quriladi; NavHost va back stack saqlanadi.
    // Shaffof bo'lmagan fon + clip: o'tishda varaq to'liq, ostidagi ekran "ko'rinib" qolmaydi.
    @Composable
    fun Localized(content: @Composable () -> Unit) =
        Box(Modifier.fillMaxSize().clipToBounds().background(KidsColors.Cream)) {
            key(language) { content() }
        }

    // Splash NavHost'dan tashqarida (overlay): graph'da hech qanday maxsus transition/route-level override yo'q,
    // shuning uchun push/pop/swipe-back butunlay kutubxona default'ida ishlaydi.
    var splashDone by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        AppNavGraph(navController, Modifier.fillMaxSize()) { content -> Localized(content) }
        AnimatedVisibility(visible = !splashDone, exit = fadeOut(tween(300))) {
            Localized { SplashScreen(onFinished = { splashDone = true }) }
        }
    }
}

@Composable
private fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier,
    localized: @Composable (@Composable () -> Unit) -> Unit,
) {
    @Composable
    fun Localized(content: @Composable () -> Unit) = localized(content)

    NavHost(navController, startDestination = HomeRoute, modifier = modifier) {
        composable<HomeRoute> { entry ->
            Localized {
                HomeScreen(
                    onOpenAnimal = { id, categoryId -> entry.ifResumed { navController.navigate(AnimalRoute(id, categoryId)) } },
                    onOpenQuiz = { entry.ifResumed { navController.navigate(QuizRoute) } },
                    onOpenSettings = { entry.ifResumed { navController.navigate(SettingsRoute) } },
                )
            }
        }
        composable<AnimalRoute> { entry ->
            val route = entry.toRoute<AnimalRoute>()
            Localized {
                AnimalScreen(
                    animalId = route.id,
                    categoryId = route.categoryId,
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                )
            }
        }
        composable<QuizRoute> { entry ->
            Localized { QuizScreen(onBack = { entry.ifResumed { navController.popBackStack() } }) }
        }
        composable<SettingsRoute> { entry ->
            Localized { SettingsScreen(onBack = { entry.ifResumed { navController.popBackStack() } }) }
        }
    }
}

/** `dropUnlessResumed` bilan bir xil qoida (parametrli callback'lar uchun): faqat RESUMED entry navigatsiya qiladi. */
private inline fun NavBackStackEntry.ifResumed(block: () -> Unit) {
    if (lifecycle.currentState == Lifecycle.State.RESUMED) block()
}
