package uz.kidsbase.animalsound.feature.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import animalsound.shared.generated.resources.Res
import animalsound.shared.generated.resources.cd_back
import animalsound.shared.generated.resources.cd_next
import animalsound.shared.generated.resources.cd_replay
import animalsound.shared.generated.resources.quiz_correct
import animalsound.shared.generated.resources.quiz_kind_name
import animalsound.shared.generated.resources.quiz_kind_sound
import animalsound.shared.generated.resources.quiz_mixed
import animalsound.shared.generated.resources.quiz_no_sound
import animalsound.shared.generated.resources.quiz_title
import animalsound.shared.generated.resources.quiz_wrong
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import uz.kidsbase.animalsound.core.ui.BigRoundButton
import uz.kidsbase.animalsound.core.ui.ClaySurface
import uz.kidsbase.animalsound.core.ui.ClayIconButton
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.core.ui.KidsIcon
import uz.kidsbase.animalsound.core.ui.KidsIconView
import uz.kidsbase.animalsound.core.ui.KidsScenes
import uz.kidsbase.animalsound.core.ui.KidsShapes
import uz.kidsbase.animalsound.core.ui.KidsTopBar
import uz.kidsbase.animalsound.core.ui.ParticleBurst
import uz.kidsbase.animalsound.core.ui.ParticleStyle
import uz.kidsbase.animalsound.core.ui.SceneBackground
import uz.kidsbase.animalsound.core.ui.SoundRings
import uz.kidsbase.animalsound.core.ui.StarBadge
import uz.kidsbase.animalsound.core.ui.StarIcon
import uz.kidsbase.animalsound.core.ui.StickerText
import uz.kidsbase.animalsound.core.ui.clayCircleSize
import uz.kidsbase.animalsound.core.ui.darken
import uz.kidsbase.animalsound.core.ui.gentleShake
import uz.kidsbase.animalsound.core.ui.miniScene
import uz.kidsbase.animalsound.core.ui.saturation
import uz.kidsbase.animalsound.core.ui.topBarContentPadding
import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.domain.QuizKind
import uz.kidsbase.animalsound.feature.animals.ui.AnimalArt
import uz.kidsbase.animalsound.feature.animals.ui.CategoryChipRow
import uz.kidsbase.animalsound.feature.animals.ui.scene
import kotlin.math.roundToInt

private const val STARS_PER_ROUND = 5

@Composable
fun QuizScreen(onBack: () -> Unit, viewModel: QuizViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var celebrate by remember { mutableIntStateOf(0) }
    var replayRings by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.solved) {
        if (state.solved) {
            celebrate++
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    // To'g'ri javobda yulduz kartadan yuqoridagi hisoblagichga uchib boradi va qo'shiladi.
    var cardCenter by remember { mutableStateOf(Offset.Unspecified) }
    var badgeCenter by remember { mutableStateOf(Offset.Unspecified) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var shownStars by remember { mutableIntStateOf(state.stars) }
    // Har uchuvchi yulduz o'z hayot siklida: ro'yxatga qo'shiladi, FlyingStar tugagach (yoki bekor bo'lsa) o'chadi.
    val flights = remember { mutableStateListOf<FlyingStarSpec>() }
    var nextFlightId by remember { mutableIntStateOf(0) }
    val latestStars by rememberUpdatedState(state.stars)
    val badgeBump = remember { Animatable(1f) }
    LaunchedEffect(state.solved, state.stars) {
        if (state.solved && state.stars > shownStars && cardCenter.isSpecified && badgeCenter.isSpecified) {
            // Faqat spawn: animatsiya FlyingStar ichida, shuning uchun bu effect bekor bo'lsa ham yulduz qotib qolmaydi.
            flights.add(FlyingStarSpec(nextFlightId++, cardCenter, badgeCenter))
        } else if (!state.solved) {
            // Keyingi savol: uchayotgan hamma yulduz tozalanadi, hisob darhol to'g'rilanadi.
            flights.clear()
            shownStars = state.stars
        } else if (flights.isEmpty()) {
            shownStars = state.stars
        }
    }
    // Yangi raund: tovush avtomatik chalinadi -> halqalar ham
    LaunchedEffect(state.target?.id) { if (state.target != null) replayRings++ }

    Box(Modifier.fillMaxSize().onGloballyPositioned { rootOrigin = it.positionInRoot() }) {
        SceneBackground(
            KidsScenes.Night,
            Modifier.fillMaxSize(),
            groundLevel = 0.86f,
            celestialAt = Offset(0.88f, 0.36f),
            backdrop = "screen_night",
        )
        BoxWithConstraints(
            Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(top = topBarContentPadding())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            val landscape = maxWidth > maxHeight
            val compact = maxHeight < 700.dp
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                val soundButton: @Composable (Dp) -> Unit = { size ->
                    SoundButton(
                        size = size,
                        pulsing = !state.solved,
                        rings = replayRings,
                        description = stringResource(Res.string.cd_replay),
                        onClick = { replayRings++; viewModel.onIntent(QuizIntent.Replay) },
                    )
                }
                val status: @Composable () -> Unit = {
                    val text = when {
                        state.solved -> stringResource(Res.string.quiz_correct)
                        state.wrongIds.isNotEmpty() -> stringResource(Res.string.quiz_wrong)
                        state.silent -> stringResource(Res.string.quiz_no_sound)
                        else -> ""
                    }
                    AnimatedContent(
                        targetState = text,
                        transitionSpec = {
                            (fadeIn(tween(150)) + scaleIn(
                                initialScale = 0.5f,
                                animationSpec = spring(
                                    dampingRatio = 0.4f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )) togetherWith
                                    (fadeOut(tween(100)) + scaleOut(targetScale = 0.8f))
                        },
                        label = "status",
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { t ->
                        if (t.isNotEmpty()) {
                            StickerText(
                                t,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (state.solved) KidsColors.Leaf.darken(0.15f) else KidsColors.Ink,
                                maxLines = 2,
                            )
                        }
                    }
                }
                val options: @Composable (Modifier) -> Unit = { modifier ->
                    Row(
                        modifier,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.options.forEachIndexed { index, animal ->
                            OptionCard(
                                animal = animal,
                                index = index,
                                name = animal.names.forLanguage(state.language),
                                wrong = animal.id in state.wrongIds,
                                correct = state.solved && animal.id == state.target?.id,
                                dimmed = state.solved && animal.id != state.target?.id,
                                onClick = { viewModel.onIntent(QuizIntent.Pick(animal.id)) },
                                modifier = Modifier.weight(1f).onGloballyPositioned {
                                    if (animal.id == state.target?.id) cardCenter =
                                        it.boundsInRoot().center
                                },
                            )
                        }
                    }
                }
                // Kartalar ajratilgan balandlikka sig'adi: status matni va "keyingi" tugmasi ustiga chiqib ketmaydi.
                val fittedOptions: @Composable (Modifier) -> Unit = { box ->
                    BoxWithConstraints(box, contentAlignment = Alignment.Center) {
                        val gap = 10.dp
                        val n = state.options.size.coerceAtLeast(1)
                        val byWidth = (maxWidth - gap * (n - 1)) / n
                        val byHeight = (maxHeight - 14.dp).coerceAtLeast(0.dp) * 0.66f
                        val cardWidth = minOf(byWidth, byHeight)
                        options(Modifier.width(cardWidth * n + gap * (n - 1)))
                    }
                }
                val next: @Composable () -> Unit = {
                    AnimatedVisibility(
                        visible = state.solved,
                        // fade ishlatilmaydi: alpha qatlami tugma soyasini chegarada kesib qo'yardi
                        enter = scaleIn(
                            spring(
                                dampingRatio = 0.45f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                        exit = scaleOut(),
                    ) {
                        NextButton(stringResource(Res.string.cd_next)) {
                            viewModel.onIntent(
                                QuizIntent.NextRound
                            )
                        }
                    }
                }

                CategoryChipRow(
                    categories = state.categories,
                    selected = state.category,
                    language = state.language,
                    allLabel = stringResource(Res.string.quiz_mixed),
                    onSelect = { viewModel.onIntent(QuizIntent.SelectCategory(it)) },
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    // Ekran chetigacha ochiladi (kesilmaydi), ichki padding bilan boshlanadi: bosh ekrandagi kabi.
                    modifier = Modifier.layout { measurable, constraints ->
                        val edge = 16.dp.roundToPx()
                        val placeable = measurable.measure(
                            constraints.copy(
                                minWidth = constraints.maxWidth + edge * 2,
                                maxWidth = constraints.maxWidth + edge * 2
                            )
                        )
                        layout(constraints.maxWidth, placeable.height) { placeable.place(-edge, 0) }
                    },
                )
                KindToggle(state.kind) { viewModel.onIntent(QuizIntent.SelectKind(it)) }

                if (landscape) {
                    Row(
                        Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            Modifier.widthIn(min = 200.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            soundButton(116.dp)
                            status()
                        }
                        Column(
                            Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            fittedOptions(Modifier.weight(1f).fillMaxWidth())
                            Box(
                                Modifier.fillMaxWidth().heightIn(min = 88.dp),
                                contentAlignment = Alignment.Center
                            ) { next() }
                        }
                    }
                } else {
                    soundButton(if (compact) 100.dp else 128.dp)
                    status()
                    fittedOptions(Modifier.weight(1f).fillMaxWidth())
                    // Joy oldindan ajratilgan: tugma chiqqanda layout sakramaydi
                    Box(
                        Modifier.fillMaxWidth().height(92.dp),
                        contentAlignment = Alignment.Center
                    ) { next() }
                }
            }
        }
        KidsTopBar(
            title = stringResource(Res.string.quiz_title),
            leading = {
                ClayIconButton(
                    KidsIcon.Back,
                    stringResource(Res.string.cd_back),
                    onBack
                )
            },
            trailing = {
                Box(
                    Modifier.onGloballyPositioned { badgeCenter = it.boundsInRoot().center }
                        .graphicsLayer { scaleX = badgeBump.value; scaleY = badgeBump.value },
                ) { StarBadge(shownStars) }
            },
        )
        flights.forEach { spec ->
            key(spec.id) {
                FlyingStar(
                    spec = spec,
                    rootOrigin = rootOrigin,
                    onFinished = { landed ->
                        flights.remove(spec)
                        if (landed) {
                            shownStars = latestStars
                            scope.launch {
                                badgeBump.snapTo(1.35f)
                                badgeBump.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow))
                            }
                        }
                    },
                )
            }
        }
        ParticleBurst(celebrate, Modifier.fillMaxSize(), style = ParticleStyle.Rain)
    }
}

internal class FlyingStarSpec(val id: Int, val from: Offset, val to: Offset)

/**
 * Bitta uchuvchi yulduz. O'z Animatable'iga ega; tugasa ([onFinished] landed=true) yoki kompozitsiyadan
 * chiqib ketsa/bekor bo'lsa (landed=false) albatta [onFinished] chaqiriladi, shuning uchun ekranda qolib ketmaydi.
 */
@Composable
internal fun FlyingStar(spec: FlyingStarSpec, rootOrigin: Offset, onFinished: (landed: Boolean) -> Unit) {
    val progress = remember { Animatable(0f) }
    val finished by rememberUpdatedState(onFinished)
    LaunchedEffect(spec) {
        var landed = false
        try {
            progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
            landed = true
        } finally {
            finished(landed)
        }
    }
    val half = with(LocalDensity.current) { 22.dp.toPx() }
    val t = progress.value
    // Yoy bo'ylab uchadi: yuqoriga ko'tarilib, keyin hisoblagichga tushadi
    val x = spec.from.x + (spec.to.x - spec.from.x) * t
    val y = spec.from.y + (spec.to.y - spec.from.y) * t -
        140f * kotlin.math.sin(t * kotlin.math.PI.toFloat()) * (1f - t * 0.4f)
    val grow = 1.5f - 0.7f * t
    StarIcon(
        filled = true,
        size = 44.dp,
        animate = false,
        modifier = Modifier
            .offset { IntOffset((x - rootOrigin.x - half).roundToInt(), (y - rootOrigin.y - half).roundToInt()) }
            .graphicsLayer { scaleX = grow; scaleY = grow },
    )
}

/** Katta tovush tugmasi: javob kutilayotganda sekin "nafas oladi" va atrofida halqalar. */
@Composable
private fun SoundButton(
    size: Dp,
    pulsing: Boolean,
    rings: Int,
    description: String,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "soundPulse")
    val pulse = transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Restart), label = "pulse",
    )
    Box(Modifier.size(size * 1.3f), contentAlignment = Alignment.Center) {
        Box(
            Modifier.fillMaxSize().drawBehind {
                if (!pulsing) return@drawBehind
                val p = pulse.value
                drawCircle(
                    Color.White.copy(alpha = 0.5f * (1f - p)),
                    radius = this.size.minDimension / 3f * (1f + 0.45f * p),
                    style = Stroke(width = 6.dp.toPx() * (1f - p) + 1f),
                )
            },
        )
        SoundRings(rings, Modifier.fillMaxSize(), color = Color.White)
        BigRoundButton(
            KidsIcon.Speaker,
            description,
            onClick,
            color = KidsColors.Sky,
            size = size,
            modifier = Modifier.graphicsLayer {
                val b =
                    if (pulsing) 1f + 0.04f * kotlin.math.sin(pulse.value * 2f * kotlin.math.PI.toFloat()) else 1f
                scaleX = b; scaleY = b
            },
        )
    }
}

@Composable
private fun NextButton(description: String, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "nextNudge")
    val nudge = transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "nudge",
    )
    BigRoundButton(
        KidsIcon.Next, description, onClick,
        color = KidsColors.Grass, size = 80.dp,
        modifier = Modifier.graphicsLayer {
            val k = 1f + 0.06f * nudge.value; scaleX = k; scaleY = k
        },
    )
}

@Composable
private fun OptionCard(
    animal: Animal,
    index: Int,
    name: String,
    wrong: Boolean,
    correct: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scene = animal.scene()
    val shake = remember { Animatable(0f) }
    val bounce = remember { Animatable(1f) }
    LaunchedEffect(wrong) { if (wrong) shake.gentleShake() }
    LaunchedEffect(correct) {
        if (correct) {
            bounce.snapTo(0.85f)
            bounce.animateTo(
                1.1f,
                spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow)
            )
        } else bounce.snapTo(1f)
    }
    val color = when {
        correct -> KidsColors.Grass
        wrong -> Color(0xFFCFC4D8)
        else -> scene.accent
    }
    Box(modifier) {
        ClaySurface(
            color = color,
            shape = KidsShapes.Blobs[(index + 1) % KidsShapes.Blobs.size],
            depth = 7.dp,
            onClick = onClick,
            enabled = !wrong,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.66f)
                .graphicsLayer {
                    translationX = shake.value.dp.toPx()
                    scaleX = bounce.value; scaleY = bounce.value
                    alpha = if (wrong) 0.55f else if (dimmed) 0.7f else 1f
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                },
        ) {
            Box(
                Modifier.fillMaxSize().padding(7.dp).clip(RoundedCornerShape(22.dp))
                    .saturation(if (wrong) 0.15f else 1f)
                    .miniScene(scene, groundLevel = 0.62f),
            ) {
                AnimalArt(
                    animal,
                    Modifier.fillMaxWidth().aspectRatio(0.9f)
                        .padding(top = 14.dp, start = 2.dp, end = 2.dp),
                    artScale = 0.66f
                )
                Box(
                    Modifier.align(Alignment.BottomCenter).padding(6.dp)
                        .clip(KidsShapes.Pill).background(Color.White.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleSmall,
                        color = KidsColors.Ink,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (correct) {
            ClaySurface(
                KidsColors.Grass, CircleShape, depth = 4.dp,
                modifier = Modifier.align(Alignment.TopEnd).clayCircleSize(40.dp, 4.dp)
                    .graphicsLayer { translationX = 6.dp.toPx(); translationY = (-6).dp.toPx() },
            ) {
                KidsIconView(KidsIcon.Check, Modifier.fillMaxSize().padding(9.dp))
            }
        }
    }
}

/** Savol turi: "Tovushni top" / "Nomni top" (segmented clay tugmalar). */
@Composable
private fun KindToggle(kind: QuizKind, onSelect: (QuizKind) -> Unit) {
    Row(
        Modifier.fillMaxWidth().widthIn(max = 480.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf(
            QuizKind.SOUND to stringResource(Res.string.quiz_kind_sound),
            QuizKind.NAME to stringResource(Res.string.quiz_kind_name),
        ).forEach { (k, label) ->
            val selected = k == kind
            ClaySurface(
                color = if (selected) KidsColors.Sun else Color(0xFFF3EEF6),
                shape = KidsShapes.Pill,
                depth = if (selected) 3.dp else 5.dp,
                onClick = { if (!selected) onSelect(k) },
                role = Role.RadioButton,
                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                    .semantics { this.selected = selected },
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = KidsColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
