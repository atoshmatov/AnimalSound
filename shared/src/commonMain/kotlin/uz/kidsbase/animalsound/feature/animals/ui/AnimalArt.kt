package uz.kidsbase.animalsound.feature.animals.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import uz.kidsbase.animalsound.core.ui.KidsScene
import uz.kidsbase.animalsound.core.ui.KidsScenes
import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory

/** Har hayvonning o'z muhiti (sahna ranglari va dekorlari): toifa bo'yicha, ba'zi hayvonlar uchun alohida. */
fun Animal.scene(): KidsScene = when (id) {
    "owl", "bat" -> KidsScenes.Night
    "duck", "frog" -> KidsScenes.Ocean
    else -> category.scene()
}

fun AnimalCategory.scene(): KidsScene = when (this) {
    AnimalCategory.FARM, AnimalCategory.PETS -> KidsScenes.Meadow
    AnimalCategory.FOREST -> KidsScenes.Forest
    AnimalCategory.SAVANNA -> KidsScenes.Savanna
    AnimalCategory.BIRDS, AnimalCategory.INSECTS -> KidsScenes.Sky
    AnimalCategory.WATER -> KidsScenes.Ocean
    AnimalCategory.REPTILES, AnimalCategory.TROPICAL -> KidsScenes.Jungle
    AnimalCategory.POLAR -> KidsScenes.Polar
}

/** Kartochka/tugma uchun hayvon muhitiga mos rang. */
fun Animal.cardColor(): Color = scene().accent

/**
 * Hayvon rasmi sahnada: orqada yumshoq halo, tagida yer soyasi, emoji'ning o'z soyasi.
 * Hayvon [AnimalArtImage] bilan chiziladi: plastilin rasm (files/animal_art/<id>.png), yo'q bo'lsa Noto emoji.
 *
 * @param idle nafas olayotgandek sekin "idle" animatsiya (faqat bitta katta hayvon uchun yoqing).
 * @param lift 0..1 sakrash balandligi (soya kichrayadi). Draw/layout fazasida o'qiladi.
 * @param artModifier faqat hayvonning o'ziga (soya/halosiz) qo'llanadi: squash, rotate va h.k.
 */
@Composable
fun AnimalArt(
    animal: Animal,
    modifier: Modifier = Modifier,
    idle: Boolean = false,
    halo: Boolean = true,
    ground: Boolean = true,
    lift: () -> Float = { 0f },
    artModifier: Modifier = Modifier,
    /** Emoji o'lchami (kvadrat tomoniga nisbatan). Kichik kartochkalarda kattaroq qiling. */
    artScale: Float = 0.56f,
    /** Katta ko'rinish (hayvon ekrani): 512px HD emoji, 128px dan crossfade bilan. */
    hd: Boolean = false,
) {
    val breath: State<Float> = if (idle) {
        rememberInfiniteTransition(label = "breath").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(1600, easing = FastOutSlowInEasing),
                RepeatMode.Reverse
            ),
            label = "breathValue",
        )
    } else remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier
            .clearAndSetSemantics { }
            .drawBehind {
                val s = size.minDimension
                val c = Offset(size.width / 2f, size.height / 2f)
                if (halo) {
                    drawCircle(
                        Brush.radialGradient(
                            listOf(
                                Color.White.copy(alpha = 0.7f),
                                Color.White.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0f)
                            ),
                            center = c - Offset(0f, s * 0.04f),
                            radius = s * 0.5f,
                        ),
                        radius = s * 0.5f,
                        center = c - Offset(0f, s * 0.04f),
                    )
                }
                if (ground) {
                    val shrink = 1f - 0.45f * lift().coerceIn(0f, 1f) - 0.04f * breath.value
                    val sw = s * 0.5f * shrink
                    val sh = s * 0.09f * shrink
                    drawOval(
                        Color(0xFF2A1636).copy(alpha = 0.2f * shrink),
                        topLeft = Offset(c.x - sw / 2f, c.y + s * 0.35f - sh / 2f),
                        size = Size(sw, sh),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val s = minOf(maxWidth, maxHeight)
        val density = LocalDensity.current
        AnimalArtImage(
            id = animal.id,
            emoji = animal.emoji,
            hd = hd,
            // Noto PNG kvadrat tomoni ~ eski font o'lchamining 1.15 baravari (bir xil vizual hajm).
            size = s * artScale * 1.15f,
            modifier = Modifier
                .graphicsLayer {
                    val b = breath.value
                    transformOrigin = TransformOrigin(0.5f, 0.92f)
                    scaleY = 1f + 0.04f * b
                    scaleX = 1f - 0.015f * b
                    translationY = s.toPx() * 0.04f - lift().coerceIn(0f, 1.2f) * s.toPx() * 0.2f
                }
                .then(artModifier),
        )
    }
}
