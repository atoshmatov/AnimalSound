package uz.kidsbase.animalsound.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Kutubxonasiz, Canvas bilan chizilgan qalin yumaloq ikonkalar (emoji'dan tiniqroq, hamma platformada bir xil). */
enum class KidsIcon { Back, Prev, Next, Gear, Question, Speaker, Lock, Star, Check, Close, Backspace, Heart }

@Composable
fun KidsIconView(icon: KidsIcon, modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier) { drawKidsIcon(icon, tint) }
}

fun DrawScope.drawKidsIcon(icon: KidsIcon, tint: Color) {
    val s = size.minDimension
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f
    fun p(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)
    val stroke = Stroke(width = s * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (icon) {
        KidsIcon.Back, KidsIcon.Prev -> {
            val path = Path().apply {
                moveTo(p(0.6f, 0.2f).x, p(0.6f, 0.2f).y)
                lineTo(p(0.3f, 0.5f).x, p(0.3f, 0.5f).y)
                lineTo(p(0.6f, 0.8f).x, p(0.6f, 0.8f).y)
            }
            drawPath(path, tint, style = stroke)
        }

        KidsIcon.Next -> {
            val path = Path().apply {
                moveTo(p(0.4f, 0.2f).x, p(0.4f, 0.2f).y)
                lineTo(p(0.7f, 0.5f).x, p(0.7f, 0.5f).y)
                lineTo(p(0.4f, 0.8f).x, p(0.4f, 0.8f).y)
            }
            drawPath(path, tint, style = stroke)
        }

        KidsIcon.Gear -> {
            val c = p(0.5f, 0.5f)
            for (i in 0 until 8) {
                rotate(i * 45f, c) {
                    drawRoundRect(
                        tint,
                        topLeft = Offset(c.x - s * 0.08f, c.y - s * 0.44f),
                        size = Size(s * 0.16f, s * 0.2f),
                        cornerRadius = CornerRadius(s * 0.05f),
                    )
                }
            }
            drawCircle(tint, radius = s * 0.3f, center = c)
            drawCircle(Color.Black.copy(alpha = 0.22f), radius = s * 0.12f, center = c)
        }

        KidsIcon.Question -> {
            val path = Path().apply {
                moveTo(p(0.32f, 0.34f).x, p(0.32f, 0.34f).y)
                cubicTo(
                    p(0.32f, 0.12f).x,
                    p(0.32f, 0.12f).y,
                    p(0.7f, 0.1f).x,
                    p(0.7f, 0.1f).y,
                    p(0.68f, 0.34f).x,
                    p(0.68f, 0.34f).y
                )
                cubicTo(
                    p(0.67f, 0.48f).x,
                    p(0.67f, 0.48f).y,
                    p(0.5f, 0.48f).x,
                    p(0.5f, 0.48f).y,
                    p(0.5f, 0.62f).x,
                    p(0.5f, 0.62f).y
                )
            }
            drawPath(path, tint, style = stroke)
            drawCircle(tint, radius = s * 0.09f, center = p(0.5f, 0.84f))
        }

        KidsIcon.Speaker -> {
            val body = Path().apply {
                moveTo(p(0.12f, 0.38f).x, p(0.12f, 0.38f).y)
                lineTo(p(0.3f, 0.38f).x, p(0.3f, 0.38f).y)
                lineTo(p(0.52f, 0.18f).x, p(0.52f, 0.18f).y)
                lineTo(p(0.52f, 0.82f).x, p(0.52f, 0.82f).y)
                lineTo(p(0.3f, 0.62f).x, p(0.3f, 0.62f).y)
                lineTo(p(0.12f, 0.62f).x, p(0.12f, 0.62f).y)
                close()
            }
            drawPath(body, tint)
            drawPath(body, tint, style = Stroke(s * 0.08f, join = StrokeJoin.Round))
            val thin = Stroke(s * 0.09f, cap = StrokeCap.Round)
            drawArc(
                tint,
                -45f,
                90f,
                false,
                topLeft = p(0.46f, 0.32f),
                size = Size(s * 0.24f, s * 0.36f),
                style = thin
            )
            drawArc(
                tint,
                -50f,
                100f,
                false,
                topLeft = p(0.46f, 0.18f),
                size = Size(s * 0.42f, s * 0.64f),
                style = thin
            )
        }

        KidsIcon.Lock -> {
            drawArc(
                tint, 180f, 180f, false,
                topLeft = p(0.28f, 0.12f), size = Size(s * 0.44f, s * 0.5f),
                style = Stroke(s * 0.12f, cap = StrokeCap.Round),
            )
            drawRoundRect(
                tint,
                topLeft = p(0.18f, 0.4f),
                size = Size(s * 0.64f, s * 0.5f),
                cornerRadius = CornerRadius(s * 0.14f)
            )
            drawCircle(Color.Black.copy(alpha = 0.25f), radius = s * 0.07f, center = p(0.5f, 0.62f))
        }

        KidsIcon.Star -> drawPath(starPath(p(0.5f, 0.53f), s * 0.48f, s * 0.22f), tint)
        KidsIcon.Check -> {
            val path = Path().apply {
                moveTo(p(0.2f, 0.52f).x, p(0.2f, 0.52f).y)
                lineTo(p(0.42f, 0.74f).x, p(0.42f, 0.74f).y)
                lineTo(p(0.8f, 0.3f).x, p(0.8f, 0.3f).y)
            }
            drawPath(path, tint, style = stroke)
        }

        KidsIcon.Close -> {
            drawLine(tint, p(0.26f, 0.26f), p(0.74f, 0.74f), s * 0.15f, StrokeCap.Round)
            drawLine(tint, p(0.74f, 0.26f), p(0.26f, 0.74f), s * 0.15f, StrokeCap.Round)
        }

        KidsIcon.Backspace -> {
            val path = Path().apply {
                moveTo(p(0.08f, 0.5f).x, p(0.08f, 0.5f).y)
                lineTo(p(0.32f, 0.22f).x, p(0.32f, 0.22f).y)
                lineTo(p(0.9f, 0.22f).x, p(0.9f, 0.22f).y)
                lineTo(p(0.9f, 0.78f).x, p(0.9f, 0.78f).y)
                lineTo(p(0.32f, 0.78f).x, p(0.32f, 0.78f).y)
                close()
            }
            drawPath(path, tint, style = Stroke(s * 0.1f, join = StrokeJoin.Round))
            drawLine(tint, p(0.46f, 0.38f), p(0.7f, 0.62f), s * 0.1f, StrokeCap.Round)
            drawLine(tint, p(0.7f, 0.38f), p(0.46f, 0.62f), s * 0.1f, StrokeCap.Round)
        }

        KidsIcon.Heart -> drawPath(heartPath(p(0.5f, 0.5f), s * 0.9f), tint)
    }
}

/** 5 burchakli yumaloqroq yulduz. */
fun starPath(center: Offset, outer: Float, inner: Float, points: Int = 5): Path = Path().apply {
    val step = PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outer else inner
        val a = -PI / 2 + i * step
        val x = center.x + (r * cos(a)).toFloat()
        val y = center.y + (r * sin(a)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

fun heartPath(center: Offset, size: Float): Path = Path().apply {
    val w = size
    val x = center.x - w / 2
    val y = center.y - w / 2
    moveTo(x + w * 0.5f, y + w * 0.88f)
    cubicTo(x + w * 0.1f, y + w * 0.6f, x - w * 0.02f, y + w * 0.3f, x + w * 0.2f, y + w * 0.14f)
    cubicTo(x + w * 0.34f, y + w * 0.04f, x + w * 0.46f, y + w * 0.12f, x + w * 0.5f, y + w * 0.24f)
    cubicTo(x + w * 0.54f, y + w * 0.12f, x + w * 0.66f, y + w * 0.04f, x + w * 0.8f, y + w * 0.14f)
    cubicTo(x + w * 1.02f, y + w * 0.3f, x + w * 0.9f, y + w * 0.6f, x + w * 0.5f, y + w * 0.88f)
    close()
}
