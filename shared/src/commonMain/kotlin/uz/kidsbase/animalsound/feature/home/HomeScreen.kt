package uz.kidsbase.animalsound.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import uz.kidsbase.animalsound.core.ui.EmojiCache
import uz.kidsbase.animalsound.core.ui.EmojiImage
import uz.kidsbase.animalsound.core.ui.ClayCoin
import uz.kidsbase.animalsound.core.ui.ClayIconButton
import uz.kidsbase.animalsound.core.ui.KidsTopBarTokens
import uz.kidsbase.animalsound.core.ui.KidsTopBar
import uz.kidsbase.animalsound.core.ui.StarIcon
import uz.kidsbase.animalsound.core.ui.topBarContentPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import animalsound.shared.generated.resources.Res
import animalsound.shared.generated.resources.all_categories
import animalsound.shared.generated.resources.category_count
import animalsound.shared.generated.resources.cd_quiz
import animalsound.shared.generated.resources.cd_settings
import animalsound.shared.generated.resources.home_title
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uz.kidsbase.animalsound.core.ui.BigRoundButton
import uz.kidsbase.animalsound.core.ui.ClaySurface
import uz.kidsbase.animalsound.core.ui.clayCircleSize
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.core.ui.KidsIcon
import uz.kidsbase.animalsound.core.ui.KidsScenes
import uz.kidsbase.animalsound.core.ui.KidsShapes
import uz.kidsbase.animalsound.core.ui.SceneBackground
import uz.kidsbase.animalsound.core.ui.rememberBackdrop
import uz.kidsbase.animalsound.core.ui.StickerText
import uz.kidsbase.animalsound.core.ui.miniScene
import uz.kidsbase.animalsound.feature.animals.ui.AnimalArt
import uz.kidsbase.animalsound.feature.animals.ui.AnimalArtImage
import uz.kidsbase.animalsound.feature.animals.ui.CategoryChipRow
import uz.kidsbase.animalsound.feature.animals.ui.scene

@Composable
fun HomeScreen(
    onOpenAnimal: (id: String, categoryId: String) -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Kirish animatsiyasi har kartochka uchun faqat bir marta (scroll qilganda ham, boshqa ekrandan
    // orqaga qaytganda ham qayta o'ynamaydi: to'plam ViewModel'da, ekran dispose bo'lsa ham saqlanadi)
    val appeared = viewModel.appearedCards

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.OpenAnimal -> onOpenAnimal(effect.id, effect.categoryId)
            }
        }
    }

    // Emoji rasmlarini oldindan dekodlab keshga olish: grid scroll'da bo'sh joy/sakrash bo'lmasin.
    // Faqat ko'rinadigan toifa (135 ta hayvonning hammasi emas).
    LaunchedEffect(state.items, state.category) { EmojiCache.preload(state.itemsOf(state.category).map { it.animal.emoji }) }

    var scrollState by remember { mutableStateOf<LazyGridState?>(null) }
    val collapseRange = with(LocalDensity.current) { 96.dp.toPx() }

    Box(Modifier.fillMaxSize().background(KidsColors.Cream)) {
        Crossfade(targetState = state.category?.scene() ?: KidsScenes.Meadow, animationSpec = tween(450), label = "homeScene") { scene ->
            SceneBackground(scene, Modifier.fillMaxSize(), groundLevel = 0.9f, celestialAt = Offset(0.56f, 0.025f), backdrop = "screen_meadow")
        }
        val side = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom).asPaddingValues()
        val layoutDirection = LocalLayoutDirection.current
        val chipsHeight = 64.dp
        // Toifa almashganda grid crossfade bo'ladi; har toifa o'z scroll holatiga ega. Kartochkalar kirish animatsiyasi (stagger) AnimalCard da.
        Crossfade(targetState = state.category, animationSpec = tween(260), label = "homeGrid") { cat ->
            val items = state.itemsOf(cat)
            val gridState = rememberLazyGridState()
            SideEffect { if (cat == state.category) scrollState = gridState }
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(minSize = 150.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(
                    start = 16.dp + side.calculateStartPadding(layoutDirection),
                    end = 16.dp + side.calculateEndPadding(layoutDirection),
                    top = topBarContentPadding(extra = chipsHeight),
                    bottom = 32.dp + side.calculateBottomPadding(),
                ),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(items, key = { _, it -> it.animal.id }) { index, item ->
                    val firstTime = item.animal.id !in appeared
                    AnimalCard(
                        item = item,
                        index = index,
                        name = item.animal.names.forLanguage(state.language),
                        animateIn = firstTime,
                        onAppeared = { appeared += item.animal.id },
                        onClick = { viewModel.onIntent(HomeIntent.AnimalClicked(item.animal.id)) },
                    )
                }
            }
        }
        CategoryChipRow(
            categories = state.categories,
            selected = state.category,
            language = state.language,
            allLabel = stringResource(Res.string.all_categories),
            onSelect = { viewModel.onIntent(HomeIntent.SelectCategory(it)) },
            contentPadding = PaddingValues(
                start = 16.dp + side.calculateStartPadding(layoutDirection),
                end = 16.dp + side.calculateEndPadding(layoutDirection),
            ),
            modifier = Modifier.padding(top = topBarContentPadding()),
        )
        HomeTopBar(
            title = stringResource(Res.string.home_title),
            collapse = {
                val g = scrollState
                if (g == null) 0f
                else if (g.firstVisibleItemIndex > 0) 1f
                else g.firstVisibleItemScrollOffset / collapseRange
            },
            onOpenQuiz = onOpenQuiz,
            onOpenSettings = onOpenSettings,
        )
    }

}

@Composable
private fun HomeTopBar(
    title: String,
    collapse: () -> Float,
    onOpenQuiz: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "header")
    // Mascot sekin chayqaladi; quiz tugmasi har ~4 soniyada bir "chaqiradi" (wiggle)
    val rock = transition.animateFloat(
        initialValue = -6f, targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "rock",
    )
    val wiggle = transition.animateFloat(
        initialValue = 0f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 4200
                0f at 3200
                -12f at 3330
                11f at 3460
                -7f at 3590
                4f at 3720
                0f at 3850
            },
        ),
        label = "wiggle",
    )
    KidsTopBar(
        title = title,
        collapse = collapse,
        leading = {
            ClayCoin(Modifier.graphicsLayer { rotationZ = rock.value }) {
                AnimalArtImage("lion", "🦁", size = KidsTopBarTokens.MascotSize)
            }
        },
        trailing = {
            ClayIconButton(
                KidsIcon.Question,
                stringResource(Res.string.cd_quiz),
                onOpenQuiz,
                modifier = Modifier.graphicsLayer { rotationZ = wiggle.value },
                color = KidsTopBarTokens.QuizFace,
            )
            ClayIconButton(
                KidsIcon.Gear,
                stringResource(Res.string.cd_settings),
                onOpenSettings,
                color = KidsTopBarTokens.SettingsFace,
            )
        },
    )
}

private val CardTilts = floatArrayOf(-1.2f, 1f, 0.7f, -0.9f, 1.3f, -0.6f)

@Composable
private fun AnimalCard(
    item: HomeItem,
    index: Int,
    name: String,
    animateIn: Boolean,
    onAppeared: () -> Unit,
    onClick: () -> Unit,
) {
    val scene = item.animal.scene()
    val backdrop = rememberBackdrop("card_${item.animal.category.id}")
    val shape = KidsShapes.Blobs[index % KidsShapes.Blobs.size]
    val tilt = CardTilts[index % CardTilts.size]
    val enter = remember { Animatable(if (animateIn) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (enter.value < 1f) {
            delay(60L * (index % 12))
            enter.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
            onAppeared()
        }
    }

    ClaySurface(
        color = scene.accent,
        shape = shape,
        depth = 7.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.84f)
            .graphicsLayer {
                val e = enter.value
                alpha = e.coerceIn(0f, 1f)
                translationY = (1f - e) * 60.dp.toPx()
                val sc = 0.8f + 0.2f * e
                scaleX = sc; scaleY = sc
                rotationZ = tilt * e
            }
            .semantics(mergeDescendants = true) {},
    ) {
        // Ichki "oyna": hayvon o'z muhitida. Burchaklar konsentrik (tashqi radius - 7dp).
        Box(
            Modifier
                .fillMaxSize()
                .padding(7.dp)
                .clip(RoundedCornerShape(24.dp))
                .miniScene(scene, backdrop = backdrop),
        ) {
            AnimalArt(
                item.animal,
                Modifier.fillMaxWidth().aspectRatio(1f).padding(start = 10.dp, end = 10.dp, top = 6.dp),
                artScale = 0.62f,
            )
            Box(
                Modifier.align(Alignment.BottomCenter).padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                    .clip(KidsShapes.Pill).background(Color.White.copy(alpha = 0.92f))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
            ) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMedium,
                    color = KidsColors.Ink,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
