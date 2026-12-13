package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Yumaloq uchli 5 qirrali yulduz. Har uch (tashqi va ichki) quadTo bilan yumshatiladi.
 * @param roundness 0..0.5: uchdan qancha masofadan egilish boshlanadi (qirra uzunligiga nisbatan).
 */
fun roundedStarPath(
    center: Offset,
    outer: Float,
    inner: Float,
    roundness: Float = 0.24f,
    points: Int = 5
): Path {
    val n = points * 2
    val pts = List(n) { i ->
        val r = if (i % 2 == 0) outer else inner
        val a = -PI / 2 + i * PI / points
        Offset(center.x + (r * cos(a)).toFloat(), center.y + (r * sin(a)).toFloat())
    }

    fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    return Path().apply {
        for (i in 0 until n) {
            val prev = pts[(i - 1 + n) % n]
            val cur = pts[i]
            val next = pts[(i + 1) % n]
            // Ichki burchaklar kamroq yumaloqlanadi (yulduz shakli saqlanadi)
            val t = if (i % 2 == 0) roundness else roundness * 0.55f
            val start = lerp(cur, prev, t)
            val end = lerp(cur, next, t)
            if (i == 0) moveTo(start.x, start.y) else lineTo(start.x, start.y)
            quadraticTo(cur.x, cur.y, end.x, end.y)
        }
        close()
    }
}

private val StarFillTop = Color(0xFFFFE066)
private val StarFillBottom = Color(0xFFFFA41B)
private val StarOutline = Color(0xFFE07A10)

/** Yulduzni gradient, yorug'lik, kontur va soya bilan chizish (bo'sh holat: xira kontur). */
fun DrawScope.drawFancyStar(filled: Boolean, emptyColor: Color = Color.White) {
    val s = size.minDimension
    val c = Offset(size.width / 2f, size.height / 2f + s * 0.03f)
    val outer = s * 0.46f
    val inner = outer * 0.5f
    val path = roundedStarPath(c, outer, inner)
    val stroke = s * 0.07f
    if (filled) {
        // soya
        translate(top = s * 0.05f) { drawPath(path, Color(0x40301040)) }
        drawPath(
            path,
            Brush.verticalGradient(
                listOf(StarFillTop, StarFillBottom),
                startY = c.y - outer,
                endY = c.y + outer
            )
        )
        clipPath(path) {
            // pastki ichki soya va yuqori-chap yorug'lik
            drawCircle(
                Color(0x33C05000),
                radius = outer * 0.9f,
                center = Offset(c.x + outer * 0.35f, c.y + outer * 0.75f)
            )
            drawOval(
                Color.White.copy(alpha = 0.6f),
                topLeft = Offset(c.x - outer * 0.55f, c.y - outer * 0.58f),
                size = Size(outer * 0.5f, outer * 0.32f),
            )
        }
        drawPath(path, StarOutline, style = Stroke(stroke, join = StrokeJoin.Round))
    } else {
        drawPath(path, emptyColor.copy(alpha = 0.45f))
        drawPath(
            path,
            Color(0xFFB9AEC4).copy(alpha = 0.85f),
            style = Stroke(stroke * 0.8f, join = StrokeJoin.Round)
        )
    }
}

/**
 * Qayta ishlatiladigan yulduz. [filled] false->true bo'lganda (va [animate]) aylanib "pop" qiladi va
 * atrofida kichik yaltirash zarralari chiqadi.
 */
@Composable
fun StarIcon(
    filled: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    animate: Boolean = true,
    emptyColor: Color = Color.White,
) {
    val pop = remember { Animatable(1f) }
    val spin = remember { Animatable(0f) }
    val sparkle = remember { Animatable(1f) }
    // Faqat haqiqiy o'zgarishda (birinchi kompozitsiyada emas) animatsiya
    val firstComposition = remember { booleanArrayOf(true) }
    LaunchedEffect(filled) {
        if (firstComposition[0]) {
            firstComposition[0] = false; return@LaunchedEffect
        }
        if (!animate || !filled) return@LaunchedEffect
        pop.snapTo(0.2f)
        spin.snapTo(-160f)
        sparkle.snapTo(0f)
        kotlinx.coroutines.coroutineScope {
            launch {
                pop.animateTo(
                    1f,
                    spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow)
                )
            }
            launch {
                spin.animateTo(
                    0f,
                    spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)
                )
            }
            launch { sparkle.animateTo(1f, tween(650, easing = LinearEasing)) }
        }
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier.fillMaxSize()
                .graphicsLayer { scaleX = pop.value; scaleY = pop.value; rotationZ = spin.value }) {
            drawFancyStar(filled, emptyColor)
        }
        // Yaltirash zarralari (to'lgan paytda)
        Canvas(Modifier.size(size * 1.9f)) {
            val p = sparkle.value
            if (p <= 0f || p >= 1f) return@Canvas
            val r0 = this.size.minDimension * 0.28f
            val r1 = this.size.minDimension * 0.5f
            for (k in 0 until 6) {
                val a = k * PI / 3 + 0.3
                val r = r0 + (r1 - r0) * p
                val pos =
                    Offset(center.x + (r * cos(a)).toFloat(), center.y + (r * sin(a)).toFloat())
                val sz = this.size.minDimension * 0.07f * (1f - p)
                drawPath(
                    starPath(pos, sz, sz * 0.35f, points = 4),
                    (if (k % 2 == 0) StarFillTop else Color.White).copy(alpha = 1f - p)
                )
            }
        }
    }
}
