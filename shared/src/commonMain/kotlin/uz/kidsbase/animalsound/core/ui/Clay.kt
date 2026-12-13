package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * "Clay" 3D sirt: pastki qalin qatlam (yon devor), gradientli yuz, yuqori yaltiroq va
 * yumshoq kontur. [pressProgress] 0..1 bo'lsa yuz pastga "botadi" (haqiqiy tugma hissi).
 * Hamma chizish draw fazasida: bosilganda recomposition bo'lmaydi.
 */
fun Modifier.clay(
    color: Color,
    shape: Shape,
    depth: Dp = KidsDimens.Depth,
    pressProgress: () -> Float = { 0f },
    outline: Boolean = true,
    gloss: Boolean = true,
    shadow: Boolean = true,
): Modifier = drawWithCache {
    val depthPx = depth.toPx()
    val faceSize = Size(size.width, (size.height - depthPx).coerceAtLeast(1f))
    val faceOutline = shape.createOutline(faceSize, layoutDirection, this)
    val facePath = Path().apply { addOutline(faceOutline) }
    val sidePath = Path().apply { addOutline(faceOutline); translate(Offset(0f, depthPx)) }
    val shadowPath =
        Path().apply { addOutline(faceOutline); translate(Offset(0f, depthPx + 4.dp.toPx())) }
    val faceBrush = Brush.verticalGradient(
        0f to color.lighten(0.22f),
        0.55f to color,
        1f to color.darken(0.06f),
        endY = faceSize.height,
    )
    val sideColor = color.darken(0.28f)
    val outlineColor = color.darken(0.38f).copy(alpha = 0.55f)
    val strokePx = KidsDimens.Outline.toPx()
    val glossBrush = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0f)),
        startY = 0f,
        endY = faceSize.height * 0.45f,
    )
    val glossInset = minOf(faceSize.width, faceSize.height) * 0.08f
    onDrawBehind {
        val p = pressProgress().coerceIn(0f, 1f)
        if (shadow) drawPath(shadowPath, Color(0x22301040))
        drawPath(sidePath, sideColor)
        translate(top = depthPx * p) {
            drawPath(facePath, faceBrush)
            if (gloss) {
                clipPath(facePath) {
                    drawRoundRect(
                        brush = glossBrush,
                        topLeft = Offset(glossInset, glossInset * 0.6f),
                        size = Size(faceSize.width - glossInset * 2, faceSize.height * 0.42f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(faceSize.height * 0.2f),
                    )
                }
            }
            if (outline) drawPath(facePath, outlineColor, style = Stroke(strokePx))
        }
    }
}

/** Dumaloq clay element o'lchami: yuz aylana bo'lib qolishi uchun balandlikka qalinlik qo'shiladi. */
fun Modifier.clayCircleSize(size: Dp, depth: Dp = KidsDimens.Depth): Modifier =
    this.then(Modifier.size(width = size, height = size + depth))

/** Bosilish holati uchun yumshoq spring (0 = qo'yib yuborilgan, 1 = bosilgan). */
@Composable
fun rememberPressProgress(source: MutableInteractionSource): State<Float> {
    val pressed by source.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = if (pressed) spring(stiffness = Spring.StiffnessHigh)
        else spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "press",
    )
}

/**
 * Asosiy qurilish bloki: clay fon + kontent yuz bilan birga botadi.
 * [onClick] null bo'lsa bosilmaydigan panel.
 */
@Composable
fun ClaySurface(
    color: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    depth: Dp = KidsDimens.Depth,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    role: Role = Role.Button,
    outline: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val press = rememberPressProgress(source)
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
    } else Modifier
    Box(
        modifier
            .graphicsLayer {
                val s = 1f - 0.03f * press.value
                scaleX = s; scaleY = s
            }
            .clay(color, shape, depth, pressProgress = { press.value }, outline = outline)
            .then(clickModifier)
            .padding(bottom = depth),
        propagateMinConstraints = true,
    ) {
        Box(
            Modifier.graphicsLayer { translationY = depth.toPx() * press.value },
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

