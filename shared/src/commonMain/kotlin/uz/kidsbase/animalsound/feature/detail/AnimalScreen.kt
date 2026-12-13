package uz.kidsbase.animalsound.feature.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import animalsound.shared.generated.resources.Res
import animalsound.shared.generated.resources.animal_btn_name
import animalsound.shared.generated.resources.animal_btn_sound
import animalsound.shared.generated.resources.cd_animal_btn_name
import animalsound.shared.generated.resources.cd_animal_btn_sound
import animalsound.shared.generated.resources.cd_back
import animalsound.shared.generated.resources.cd_next
import animalsound.shared.generated.resources.cd_prev
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import uz.kidsbase.animalsound.core.ui.AutoSizeStickerText
import uz.kidsbase.animalsound.core.ui.BigRoundButton
import uz.kidsbase.animalsound.core.ui.ChunkyButton
import uz.kidsbase.animalsound.core.ui.ClayIconButton
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.core.ui.KidsIcon
import uz.kidsbase.animalsound.core.ui.KidsTopBar
import uz.kidsbase.animalsound.core.ui.ParticleBurst
import uz.kidsbase.animalsound.core.ui.SceneBackground
import uz.kidsbase.animalsound.core.ui.topBarContentPadding
import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.ui.AnimalArt
import uz.kidsbase.animalsound.feature.animals.ui.scene

@Composable
fun AnimalScreen(animalId: String, categoryId: String = "", onBack: () -> Unit) {
    val viewModel: AnimalViewModel =
        koinViewModel(parameters = { parametersOf(animalId, categoryId) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    val animal = state.animal ?: return
    // +1 = keyingisiga (o'ngdan kiradi), -1 = oldingisiga
    var direction by remember { mutableIntStateOf(1) }
    val name = animal.names.forLanguage(state.language)
    // Ekran yopilganda (orqaga/almashganda) hamma ovozni to'xtat.
    DisposableEffect(Unit) { onDispose { viewModel.onIntent(AnimalIntent.Stop) } }
    // Orqaga o'tish animatsiyasi/swipe boshlanishi bilan (entry RESUMED dan chiqadi) yoki ilova fonga ketganda
    // ovoz darhol to'xtaydi: dispose bo'lishini (animatsiya oxirini) kutmaydi.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.onIntent(AnimalIntent.Stop) }
    val goNext = {
        if (state.hasNext) {
            direction = 1; viewModel.onIntent(AnimalIntent.Next)
        }
    }
    val goPrev = {
        if (state.hasPrev) {
            direction = -1; viewModel.onIntent(AnimalIntent.Prev)
        }
    }

    Box(Modifier.fillMaxSize()) {
        // Toifaga mos plastilin yashash muhiti (`stage_<categoryId>`); rasm yo'q bo'lsa chizilgan sahna fallback.
        Crossfade(
            targetState = animal.scene() to "stage_${animal.category.id}",
            animationSpec = tween(450),
            label = "scene"
        ) { (scene, stage) ->
            SceneBackground(scene, Modifier.fillMaxSize(), groundLevel = 0.74f, backdrop = stage)
        }
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(top = topBarContentPadding())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .swipeToNavigate(onNext = goNext, onPrev = goPrev),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(
                targetState = animal,
                transitionSpec = {
                    (slideInHorizontally(
                        spring(
                            dampingRatio = 0.75f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { direction * it / 2 } +
                            fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.7f,
                        animationSpec = spring(dampingRatio = 0.6f)
                    )) togetherWith
                            (slideOutHorizontally(tween(260)) { -direction * it / 2 } + fadeOut(
                                tween(200)
                            ) + scaleOut(targetScale = 0.8f)) using
                            SizeTransform(clip = false)
                },
                contentKey = { it.id },
                label = "stage",
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { shown ->
                AnimalStage(
                    shown,
                    tapCount = state.tapCount,
                    onTap = { viewModel.onIntent(AnimalIntent.Tap) })
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val soundLabel = stringResource(Res.string.animal_btn_sound)
                val nameLabel = stringResource(Res.string.animal_btn_name)
                val soundCd = stringResource(Res.string.cd_animal_btn_sound)
                val nameCd = stringResource(Res.string.cd_animal_btn_name)
                ChunkyButton(
                    text = soundLabel,
                    onClick = { viewModel.onIntent(AnimalIntent.PlaySound) },
                    color = KidsColors.Grass,
                    icon = KidsIcon.Speaker,
                    enabled = animal.hasSound,
                    modifier = Modifier.weight(1f).widthIn(max = 220.dp).heightIn(min = 64.dp)
                        .semantics { contentDescription = soundCd },
                )
                ChunkyButton(
                    text = nameLabel,
                    onClick = { viewModel.onIntent(AnimalIntent.PlayName) },
                    color = KidsColors.Sky,
                    icon = KidsIcon.Question,
                    modifier = Modifier.weight(1f).widthIn(max = 220.dp).heightIn(min = 64.dp)
                        .semantics { contentDescription = nameCd },
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BigRoundButton(
                    KidsIcon.Prev,
                    stringResource(Res.string.cd_prev),
                    goPrev,
                    color = KidsColors.Sun,
                    size = 80.dp,
                    enabled = state.hasPrev
                )
                // Nom: bir yondan chiqib, qarshi yondan spring bilan kiradi; uzun nomlar avtomatik kichrayadi
                AnimatedContent(
                    targetState = name,
                    transitionSpec = {
                        (slideInHorizontally(
                            spring(
                                dampingRatio = 0.7f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { direction * it } +
                                fadeIn(tween(200))) togetherWith
                                (slideOutHorizontally(tween(220)) { -direction * it } + fadeOut(
                                    tween(160)
                                )) using
                                SizeTransform(clip = false)
                    },
                    contentAlignment = Alignment.Center,
                    label = "name",
                    modifier = Modifier.weight(1f),
                ) { text ->
                    AutoSizeStickerText(
                        text,
                        style = MaterialTheme.typography.displaySmall,
                        strokeWidth = 9.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                BigRoundButton(
                    KidsIcon.Next,
                    stringResource(Res.string.cd_next),
                    goNext,
                    color = KidsColors.Sun,
                    size = 80.dp,
                    enabled = state.hasNext
                )
            }
        }
        KidsTopBar(
            leading = {
                ClayIconButton(KidsIcon.Back, stringResource(Res.string.cd_back), {
                    viewModel.onIntent(AnimalIntent.Stop)
                    onBack()
                })
            },
        )
    }
}

/**
 * Gorizontal swipe: chapga = keyingisi, o'ngga = oldingisi.
 * Ekranning chap chetidan boshlangan swipe e'tiborsiz qoldiriladi: u tizimning "orqaga" (iOS edge-swipe /
 * Android predictive back) imo-ishorasi; aks holda orqaga qaytish bilan birga "oldingi hayvon" ham ishga tushib,
 * animatsiya yo'nalishi chalkashib ketardi.
 */
private fun Modifier.swipeToNavigate(onNext: () -> Unit, onPrev: () -> Unit): Modifier =
    pointerInput(Unit) {
        val threshold = 72.dp.toPx()
        // Column ekran chetidan ~16dp ichkarida boshlanadi: 24dp + slop ~ ekranning chap ~40dp qismi.
        val edgeZone = 24.dp.toPx()
        var total = 0f
        var ignore = false
        detectHorizontalDragGestures(
            onDragStart = { start ->
                total = 0f
                ignore = start.x < edgeZone
            },
            onDragEnd = {
                if (!ignore) {
                    if (total < -threshold) onNext() else if (total > threshold) onPrev()
                }
            },
        ) { change, dx ->
            if (!ignore) change.consume()
            total += dx
        }
    }

/** Sahnadagi katta hayvon: bosilganda squash-and-stretch sakrash + silkinish + tovush halqalari + zarrachalar. */
@Composable
private fun AnimalStage(animal: Animal, tapCount: Int, onTap: () -> Unit) {
    val lift = remember { Animatable(0f) }
    val squash = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val latestTap by rememberUpdatedState(onTap)
    LaunchedEffect(tapCount) {
        if (tapCount == 0) return@LaunchedEffect
        launch {
            squash.animateTo(1f, tween(90))
            launch { squash.animateTo(-0.7f, tween(180, easing = FastOutSlowInEasing)) }
            lift.animateTo(1f, tween(230, easing = FastOutSlowInEasing))
            lift.animateTo(0f, tween(220, easing = androidx.compose.animation.core.EaseInQuad))
            squash.snapTo(0.8f)
            squash.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessMedium))
        }
        launch {
            for (r in listOf(-9f, 9f, -6f, 6f, -2f, 0f)) rotation.animateTo(r, tween(75))
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier.widthIn(max = 420.dp).fillMaxSize()
                .aspectRatio(1f, matchHeightConstraintsFirst = true),
            contentAlignment = Alignment.Center,
        ) {
            StageRings(tapCount, Modifier.fillMaxSize(0.95f))
            AnimalArt(
                animal,
                Modifier
                    .fillMaxSize(0.78f)
                    .align(Alignment.BottomCenter)
                    .clickable(
                        remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { latestTap() }),
                idle = true,
                hd = true,
                lift = { lift.value },
                artModifier = Modifier.graphicsLayer {
                    val s = squash.value
                    transformOrigin = TransformOrigin(0.5f, 0.9f)
                    scaleY = 1f - 0.16f * s
                    scaleX = 1f + 0.12f * s
                    rotationZ = rotation.value
                },
            )
            ParticleBurst(
                tapCount,
                Modifier.fillMaxSize(),
                origin = androidx.compose.ui.geometry.Offset(0.5f, 0.4f)
            )
        }
    }
}

/**
 * Tovush halqalari: ingichka va juda shaffof (eng ko'pi ~0.16 alpha) - sahnani oqartirib "xira" qilmaydi.
 * (core.ui.SoundRings 0.7 alpha va qalin chiziq edi.)
 */
@Composable
private fun StageRings(trigger: Int, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1300, easing = androidx.compose.animation.core.LinearEasing))
    }
    androidx.compose.foundation.Canvas(modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val base = size.minDimension / 2f
        for (k in 0 until 3) {
            val lp = ((p - k * 0.16f) / 0.68f).coerceIn(0f, 1f)
            if (lp <= 0f || lp >= 1f) continue
            val eased = 1f - (1f - lp) * (1f - lp)
            drawCircle(
                Color.White.copy(alpha = RING_MAX_ALPHA * (1f - lp)),
                radius = base * (0.55f + 0.5f * eased),
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = base * 0.02f * (1f - lp) + 1.5f),
            )
        }
    }
}

private const val RING_MAX_ALPHA = 0.16f
