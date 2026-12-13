package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Yumshoq spring bilan bosilganda kichrayadigan modifier (clay bo'lmagan elementlar uchun). */
@Composable
fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed = interactionSource.collectIsPressedAsState().value
    val scale = animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pressScale",
    )
    return this.graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}

/**
 * "Sticker" matn: qalin oq kontur + yumshoq soya + rangli ichki qism.
 * Sarlavhalar va hayvon nomlari uchun.
 */
@Composable
fun StickerText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = KidsColors.Ink,
    strokeColor: Color = Color.White,
    strokeWidth: Dp = 7.dp,
    maxLines: Int = 1,
) {
    val strokePx = with(androidx.compose.ui.platform.LocalDensity.current) { strokeWidth.toPx() }
    // Kontur va soya layout chegarasidan chiqmasligi uchun ichki joy (AnimatedContent kesib qo'ymaydi)
    Box(
        modifier.padding(horizontal = strokeWidth * 0.6f, vertical = strokeWidth * 0.4f),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = style.copy(
                color = strokeColor,
                drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round),
                shadow = Shadow(
                    Color(0x40301040),
                    offset = Offset(0f, strokePx * 0.6f),
                    blurRadius = strokePx * 0.8f
                ),
            ),
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clearAndSetSemantics { },
        )
        Text(
            text,
            style = style.copy(color = color),
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Katta dumaloq clay tugma, Canvas ikonka bilan (>= 64dp). */
@Composable
fun BigRoundButton(
    icon: KidsIcon,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = KidsColors.Sun,
    iconTint: Color = Color.White,
    size: Dp = KidsDimens.MinTouch + 8.dp,
    enabled: Boolean = true,
) {
    val depth = if (size >= 96.dp) KidsDimens.DepthLarge else KidsDimens.Depth
    ClaySurface(
        color = if (enabled) color else Color(0xFFD9D2DE),
        shape = CircleShape,
        depth = depth,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .clayCircleSize(size, depth)
            .graphicsLayer {
                alpha = if (enabled) 1f else 0.6f
                // offscreen qatlam tugma soyasini chegarada kesib qo'yadi
                compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
            }
            .semantics { this.contentDescription = contentDescription },
    ) {
        KidsIconView(
            icon,
            Modifier.fillMaxSize().padding(size * 0.26f),
            tint = if (enabled) iconTint else Color.White,
        )
    }
}

/** Keng pill clay tugma: matn (+ ixtiyoriy ikonka). Ota-onalar ekranlari va asosiy harakatlar uchun. */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = KidsColors.Orange,
    contentColor: Color = Color.White,
    icon: KidsIcon? = null,
    enabled: Boolean = true,
) {
    ClaySurface(
        color = if (enabled) color else Color(0xFFD9D2DE),
        shape = KidsShapes.Pill,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = KidsDimens.MinTouch + KidsDimens.Depth),
    ) {
        Row(
            Modifier.padding(PaddingValues(horizontal = 24.dp, vertical = 12.dp)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        ) {
            if (icon == KidsIcon.Star) StarIcon(filled = true, size = 30.dp, animate = false)
            else if (icon != null) KidsIconView(icon, Modifier.size(26.dp), tint = contentColor)
            Text(
                text,
                style = MaterialTheme.typography.labelLarge.copy(
                    shadow = if (contentColor == Color.White) Shadow(
                        color.darken(0.4f).copy(alpha = 0.45f), Offset(0f, 2f), 2f
                    ) else null,
                ),
                color = contentColor,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Eski API mosligi: [ChunkyButton] ga yo'naltiradi. */
@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true
) {
    ChunkyButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        color = if (filled) KidsColors.Orange else KidsColors.Paper,
        contentColor = if (filled) Color.White else KidsColors.Orange.darken(0.15f),
    )
}

/** Yulduzchalar hisoblagichi: son o'zgarganda "pop" qiladi. */
@Composable
fun StarBadge(count: Int, modifier: Modifier = Modifier) {
    val pop = remember { Animatable(1f) }
    LaunchedEffect(count) {
        pop.snapTo(1.35f)
        pop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow))
    }
    // Asl dizayn: krem (Paper) clay pill, ichida yumaloq uchli oltin yulduz va to'q son
    ClaySurface(
        color = KidsColors.Paper,
        shape = KidsShapes.Pill,
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp + KidsDimens.Depth)
            .semantics(mergeDescendants = true) {},
        role = Role.Image,
    ) {
        Row(
            Modifier.padding(start = 10.dp, end = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StarIcon(
                filled = true,
                modifier = Modifier.scale(pop.value),
                size = 36.dp,
                animate = false,
            )
            Text(
                "$count",
                style = MaterialTheme.typography.headlineSmall,
                color = KidsColors.Ink,
            )
        }
    }
}

/** Kontentni rangsizlantirish (masalan quiz'dagi noto'g'ri javob). [saturation] 0 = kulrang, 1 = asl. */
fun Modifier.saturation(saturation: Float): Modifier =
    if (saturation >= 1f) this else drawWithContent {
        val paint = Paint().apply {
            colorFilter =
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(saturation) })
        }
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, size), paint)
            drawContent()
            canvas.restore()
        }
    }

/**
 * [StickerText] avtomatik o'lcham bilan: bitta qatorga sig'maguncha shriftni kichraytiradi
 * (eng kami [minScale]). Uzun nomlar ("Ko'rshapalak") ham kesilmaydi.
 */
@Composable
fun AutoSizeStickerText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = KidsColors.Ink,
    strokeWidth: Dp = 7.dp,
    minScale: Float = 0.5f,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val available =
            constraints.maxWidth.toFloat() - with(density) { (strokeWidth * 1.2f).toPx() }
        val fitted = remember(text, style, available) {
            val width =
                measurer.measure(text, style, maxLines = 1, softWrap = false).size.width.toFloat()
            if (constraints.hasBoundedWidth && width > available && width > 0f) {
                val scale = (available / width * 0.98f).coerceAtLeast(minScale)
                style.copy(fontSize = style.fontSize * scale, lineHeight = style.lineHeight * scale)
            } else style
        }
        StickerText(text, style = fitted, color = color, strokeWidth = strokeWidth, maxLines = 1)
    }
}
