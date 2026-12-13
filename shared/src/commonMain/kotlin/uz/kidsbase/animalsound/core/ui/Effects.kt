package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ParticleStyle {
    /** Markazdan portlash: yulduzcha va yurakchalar (hayvon bosilganda). */
    Burst,

    /** Butun ekran bo'ylab tushadigan konfetti + yulduzlar (to'g'ri javob). */
    Rain,
}

private fun rnd(i: Int, salt: Int): Float {
    var x = i * 1103515245 + salt * 12345 + 0x5bd1e995
    x = (x xor (x ushr 15)) * 0x2c1b3c6d
    x = x xor (x ushr 12)
    return (x and 0xFFFF) / 65535f
}

private val DefaultParticleColors = listOf(
    KidsColors.Sun,
    KidsColors.Berry,
    KidsColors.Sky,
    KidsColors.Grass,
    KidsColors.Grape,
    KidsColors.Orange,
)

/**
 * Bir martalik zarrachalar effekti. [trigger] o'zgarganda (va > 0) qayta o'ynaydi.
 * Pointer'larni ushlamaydi, faqat chizadi.
 */
@Composable
fun ParticleBurst(
    trigger: Int,
    modifier: Modifier = Modifier,
    style: ParticleStyle = ParticleStyle.Burst,
    origin: Offset = Offset(0.5f, 0.45f),
    count: Int = if (style == ParticleStyle.Burst) 16 else 46,
    colors: List<Color> = DefaultParticleColors,
    durationMillis: Int = if (style == ParticleStyle.Burst) 950 else 2200,
) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis, easing = LinearEasing))
    }
    Canvas(modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val unit = size.minDimension
        for (i in 0 until count) {
            val seed = trigger * 97 + i
            val color = colors[i % colors.size]
            val kind = i % 3
            when (style) {
                ParticleStyle.Burst -> {
                    val angle = rnd(seed, 1) * 2 * PI
                    val speed = unit * (0.28f + 0.22f * rnd(seed, 2))
                    val ease = 1f - (1f - p) * (1f - p) * (1f - p)
                    val pos = Offset(
                        size.width * origin.x + (cos(angle) * speed * ease).toFloat(),
                        size.height * origin.y + (sin(angle) * speed * ease).toFloat() + unit * 0.12f * p * p,
                    )
                    val r =
                        unit * (0.018f + 0.014f * rnd(seed, 3)) * (if (p < 0.15f) p / 0.15f else 1f)
                    val alpha = (1f - p * p).coerceIn(0f, 1f)
                    drawParticle(
                        kind,
                        pos,
                        r,
                        color.copy(alpha = alpha),
                        rotation = p * 220f * (rnd(seed, 4) - 0.5f)
                    )
                }

                ParticleStyle.Rain -> {
                    val delay = rnd(seed, 5) * 0.35f
                    val lp = ((p - delay) / (1f - delay)).coerceIn(0f, 1f)
                    if (lp <= 0f) continue
                    val x = size.width * rnd(seed, 6) + unit * 0.05f * sin(lp * 10f + i)
                    val y = -unit * 0.1f + (size.height + unit * 0.2f) * lp * (0.75f + 0.25f * rnd(
                        seed,
                        7
                    ))
                    val r = unit * (0.018f + 0.016f * rnd(seed, 8))
                    val alpha = if (lp > 0.85f) (1f - lp) / 0.15f else 1f
                    drawParticle(
                        if (kind == 2) 3 else kind,
                        Offset(x, y),
                        r,
                        color.copy(alpha = alpha),
                        rotation = lp * 720f * (rnd(seed, 9) - 0.5f)
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawParticle(
    kind: Int, pos: Offset, r: Float, color: Color, rotation: Float,
) {
    rotate(rotation, pos) {
        when (kind) {
            0 -> drawPath(roundedStarPath(pos, r * 1.5f, r * 0.75f), color)
            1 -> drawPath(heartPath(pos, r * 2.2f), color)
            2 -> drawCircle(color, r * 0.8f, pos)
            else -> drawRect(
                color,
                Offset(pos.x - r * 0.5f, pos.y - r),
                Size(r, r * 2f)
            ) // konfetti lentasi
        }
    }
}

/** Tovush halqalari: markazdan tarqaladigan 3 ta yumshoq doira (tovush chiqqanini ko'rsatadi). */
@Composable
fun SoundRings(trigger: Int, modifier: Modifier = Modifier, color: Color = Color.White) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1300, easing = LinearEasing))
    }
    Canvas(modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val base = size.minDimension / 2f
        for (k in 0 until 3) {
            val lp = ((p - k * 0.16f) / 0.68f).coerceIn(0f, 1f)
            if (lp <= 0f || lp >= 1f) continue
            val eased = 1f - (1f - lp) * (1f - lp)
            drawCircle(
                color.copy(alpha = 0.7f * (1f - lp)),
                radius = base * (0.55f + 0.5f * eased),
                center = center,
                style = Stroke(width = base * 0.06f * (1f - lp) + 2f),
            )
        }
    }
}
