package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** Yer turi: tepaliklar, to'lqinlar yoki qor. */
enum class SceneGround { Hills, Waves, Snow }

/** Havoda suzuvchi dekor. */
enum class SceneFloaters { Sparkles, Bubbles, Snowflakes, Fireflies, Leaves, Petals }

/**
 * Bitta muhit (sahna) ranglari va dekorlari. Hayvon muhitlari (ferma, o'rmon, suv...) shu
 * tokenlardan quriladi; feature qatlami qaysi hayvonga qaysi sahna ekanini o'zi tanlaydi.
 */
@Immutable
data class KidsScene(
    val skyTop: Color,
    val skyBottom: Color,
    val hillBack: Color,
    val hillFront: Color,
    val ground: SceneGround = SceneGround.Hills,
    val floaters: SceneFloaters = SceneFloaters.Sparkles,
    val celestial: Color = KidsColors.Sun,
    val night: Boolean = false,
    val trees: Color? = null,
    val flowers: Boolean = false,
    /** Shu sahnaga mos tugma/plashka rangi. */
    val accent: Color = hillFront,
)

object KidsScenes {
    val Meadow = KidsScene(
        skyTop = Color(0xFF6FCBFF), skyBottom = Color(0xFFD9F4FF),
        hillBack = Color(0xFF9BE07A), hillFront = Color(0xFF5DC452),
        floaters = SceneFloaters.Petals, flowers = true, accent = Color(0xFF4DB84A),
    )
    val Forest = KidsScene(
        skyTop = Color(0xFF8ED8C8), skyBottom = Color(0xFFE6FAEC),
        hillBack = Color(0xFF6CC17A), hillFront = Color(0xFF3EA35A),
        floaters = SceneFloaters.Leaves, trees = Color(0xFF2F8A4E), accent = Color(0xFF379A55),
    )
    val Jungle = KidsScene(
        skyTop = Color(0xFF55D6B0), skyBottom = Color(0xFFDDF9C9),
        hillBack = Color(0xFF52B957), hillFront = Color(0xFF2E9C4B),
        floaters = SceneFloaters.Leaves, trees = Color(0xFF1F7F45), accent = Color(0xFF2A9A5C),
    )
    val Savanna = KidsScene(
        skyTop = Color(0xFFFFB74D),
        skyBottom = Color(0xFFFFEDC2),
        hillBack = Color(0xFFF2C56B),
        hillFront = Color(0xFFE0A443),
        floaters = SceneFloaters.Sparkles,
        celestial = Color(0xFFFFE07A),
        accent = Color(0xFFE8963A),
    )
    val Ocean = KidsScene(
        skyTop = Color(0xFF48B8FF), skyBottom = Color(0xFFCDEFFF),
        hillBack = Color(0xFF5AC8F5), hillFront = Color(0xFF2A9BE6),
        ground = SceneGround.Waves, floaters = SceneFloaters.Bubbles, accent = Color(0xFF2B8FE0),
    )
    val Polar = KidsScene(
        skyTop = Color(0xFF8FC8FF), skyBottom = Color(0xFFEFF7FF),
        hillBack = Color(0xFFDDEBFA), hillFront = Color(0xFFFFFFFF),
        ground = SceneGround.Snow, floaters = SceneFloaters.Snowflakes, accent = Color(0xFF5AA7E8),
    )
    val Sky = KidsScene(
        skyTop = Color(0xFFB59BFF), skyBottom = Color(0xFFFFE1F0),
        hillBack = Color(0xFFB4E68F), hillFront = Color(0xFF7BD06A),
        floaters = SceneFloaters.Sparkles, flowers = true, accent = Color(0xFF9A7BFF),
    )
    val Night = KidsScene(
        skyTop = Color(0xFF2B2A6B), skyBottom = Color(0xFF6A5BC2),
        hillBack = Color(0xFF3C5C9E), hillFront = Color(0xFF2E4A86),
        floaters = SceneFloaters.Fireflies, celestial = Color(0xFFFFF1B8), night = true,
        trees = Color(0xFF243C70), accent = Color(0xFF6A5BC2),
    )
}

/** Sahnalar uchun yagona sekin "soat": 0..1, [periodMillis] da takrorlanadi. Faqat draw fazasida o'qing. */
@Composable
fun rememberSceneClock(periodMillis: Int = 60_000): State<Float> {
    val transition = rememberInfiniteTransition(label = "sceneClock")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(periodMillis, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "sceneClockValue",
    )
}

/**
 * To'liq ekran sahna foni: gradient osmon, quyosh/oy, suzuvchi bulutlar (parallax), tepaliklar,
 * dekor zarrachalar. Animatsiya faqat qayta chizish (recomposition yo'q).
 * @param groundLevel old tepalik cho'qqisi ekran balandligining qaysi ulushida.
 */
@Composable
fun SceneBackground(
    scene: KidsScene,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    groundLevel: Float = 0.8f,
    celestialAt: Offset? = null,
    /** `files/bg/<backdrop>.webp` fon rasmi (masalan "screen_meadow"); yo'q bo'lsa chizilgan sahna. */
    backdrop: String? = null,
) {
    val art = rememberBackdrop(backdrop)
    val clock = if (animated) rememberSceneClock() else remember { mutableFloatStateOf(0.13f) }
    Spacer(
        modifier.drawWithCache {
            val sky = Brush.verticalGradient(listOf(scene.skyTop, scene.skyBottom))
            onDrawBehind {
                drawScene(
                    scene,
                    sky,
                    clock.value,
                    groundLevel,
                    compact = false,
                    celestialAt = celestialAt,
                    backdrop = art,
                )
            }
        },
    )
}

/** Kartochkalar uchun statik mini-sahna (har kartochka o'z muhiti ranglarida). */
fun Modifier.miniScene(scene: KidsScene, groundLevel: Float = 0.74f, backdrop: ImageBitmap? = null): Modifier = drawWithCache {
    val sky = Brush.verticalGradient(listOf(scene.skyTop, scene.skyBottom))
    onDrawBehind { drawScene(scene, sky, 0.13f, groundLevel, compact = true, backdrop = backdrop) }
}

private fun hash(i: Int, salt: Int): Float {
    var x = i * 374761393 + salt * 668265263
    x = (x xor (x ushr 13)) * 1274126177
    x = x xor (x ushr 16)
    return (x and 0xFFFF) / 65535f
}

private const val TAU = (2 * PI).toFloat()

fun DrawScope.drawScene(
    scene: KidsScene,
    sky: Brush,
    t: Float,
    groundLevel: Float,
    compact: Boolean,
    celestialAt: Offset? = null,
    backdrop: ImageBitmap? = null,
) {
    val w = size.width
    val h = size.height
    val unit = minOf(w, h)
    drawRect(sky)
    if (backdrop != null) {
        drawBackdrop(backdrop)
        // Karta: faqat rasm. Ekran: rasm ustida faqat suzuvchi zarrachalar (rasmning o'z bulutlari bor).
        if (compact) return
        drawFloaters(scene.floaters, t, unit)
        return
    }

    // Quyosh / oy
    val cR = if (compact) unit * 0.12f else unit * 0.085f
    val c = when {
        compact -> Offset(w * 0.8f, h * 0.2f)
        celestialAt != null -> Offset(w * celestialAt.x, h * celestialAt.y)
        else -> Offset(w * 0.82f, minOf(h * 0.14f, unit * 0.32f))
    }
    if (scene.night) {
        for (i in 0 until if (compact) 6 else 22) {
            val tw = if (compact) 1f else 0.5f + 0.5f * sin(t * TAU * (2 + i % 3) + i)
            drawCircle(
                Color.White.copy(alpha = 0.35f + 0.55f * tw),
                radius = unit * (0.006f + 0.006f * hash(i, 9)),
                center = Offset(w * hash(i, 1), h * groundLevel * 0.8f * hash(i, 2)),
            )
        }
        drawCircle(scene.celestial.copy(alpha = 0.18f), cR * 1.9f, c)
        drawCircle(scene.celestial, cR, c)
        drawCircle(scene.skyTop, cR * 0.82f, c + Offset(cR * 0.45f, -cR * 0.25f))
    } else if (!compact) {
        drawCircle(
            Brush.radialGradient(
                listOf(
                    scene.celestial.copy(alpha = 0.55f),
                    scene.celestial.copy(alpha = 0f)
                ), c, cR * 2.6f
            ),
            cR * 2.6f, c,
        )
        run {
            rotate(t * 360f * 3f, c) {
                for (i in 0 until 10) {
                    rotate(i * 36f, c) {
                        drawLine(
                            scene.celestial.copy(alpha = 0.75f),
                            Offset(c.x, c.y - cR * 1.35f), Offset(c.x, c.y - cR * 1.75f),
                            strokeWidth = cR * 0.22f, cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
        drawCircle(scene.celestial.lighten(0.2f), cR, c)
        drawCircle(Color.White.copy(alpha = 0.35f), cR * 0.45f, c + Offset(-cR * 0.3f, -cR * 0.3f))
    }

    // Bulutlar (parallax: uzoqdagisi sekinroq, kichikroq, xiraroq)
    val cloudCount = if (compact) 1 else 3
    for (i in 0 until cloudCount) {
        val speed = (i + 1).toFloat()
        val scale = if (compact) unit * 0.22f else unit * (0.16f + 0.07f * i)
        val span = w + scale * 3f
        val x = if (compact) w * 0.22f else ((hash(i, 3) + t * speed) % 1f) * span - scale * 1.5f
        val y =
            if (compact) h * 0.24f else h * groundLevel * (0.16f + 0.2f * i) + unit * 0.02f * sin(t * TAU * 4 + i)
        drawCloud(
            Offset(x, y),
            scale,
            Color.White.copy(alpha = if (scene.night) 0.18f else 0.6f + 0.13f * i)
        )
    }

    val ground = h * groundLevel
    val shift = if (scene.ground == SceneGround.Waves) t * TAU * 12f else sin(t * TAU) * 0.15f

    // Orqa tepalik + daraxtlar
    drawHill(
        scene.hillBack,
        ground - unit * (if (compact) 0.1f else 0.09f),
        unit * 0.05f,
        1.7f,
        0.8f + shift * 0.6f,
        wave = scene.ground == SceneGround.Waves
    )
    scene.trees?.let { treeColor ->
        val count = if (compact) 2 else 5
        for (i in 0 until count) {
            val tx = w * (0.08f + (i + hash(i, 5) * 0.5f) / count)
            val ty =
                ground - unit * (if (compact) 0.08f else 0.07f) + unit * 0.03f * sin(tx / w * 1.7f * TAU / 2)
            val r = unit * (if (compact) 0.08f else 0.055f) * (0.8f + 0.4f * hash(i, 6))
            drawRoundRect(
                treeColor.darken(0.3f),
                Offset(tx - r * 0.15f, ty - r * 0.6f),
                Size(r * 0.3f, r * 1.1f),
                CornerRadius(r * 0.1f)
            )
            drawCircle(treeColor, r, Offset(tx, ty - r * 1.1f))
            drawCircle(treeColor.lighten(0.15f), r * 0.45f, Offset(tx - r * 0.3f, ty - r * 1.35f))
        }
    }

    // Old tepalik
    drawHill(
        scene.hillFront,
        ground,
        unit * 0.04f,
        1.1f,
        2.3f + shift,
        wave = scene.ground == SceneGround.Waves
    )
    if (scene.ground == SceneGround.Waves) {
        // to'lqin ko'piklari
        drawHill(
            Color.White.copy(alpha = 0.35f),
            ground + unit * 0.05f,
            unit * 0.02f,
            3f,
            shift * 1.3f,
            wave = true,
            fill = false
        )
    }
    if (scene.ground == SceneGround.Snow) {
        drawCircle(
            Color.White.copy(alpha = 0.7f),
            unit * 0.25f,
            Offset(w * 0.15f, ground + unit * 0.2f)
        )
    }
    if (scene.flowers && !compact) {
        val petals = listOf(KidsColors.Berry, Color.White, KidsColors.Sun, KidsColors.Grape)
        for (i in 0 until 9) {
            val fx = w * hash(i, 7)
            val fy = ground + (h - ground) * (0.25f + 0.6f * hash(i, 8))
            val fr = unit * 0.012f
            val col = petals[i % petals.size]
            for (k in 0 until 4) {
                val a = k * TAU / 4
                drawCircle(
                    col,
                    fr,
                    Offset(fx + fr * 1.1f * kotlin.math.cos(a), fy + fr * 1.1f * sin(a))
                )
            }
            drawCircle(KidsColors.Sun.darken(0.1f), fr * 0.8f, Offset(fx, fy))
        }
    }

    // Suzuvchi dekor
    if (!compact) drawFloaters(scene.floaters, t, unit)
}

/** Rasmni ContentScale.Crop kabi (markazdan kesib) butun maydonga chizadi. */
private fun DrawScope.drawBackdrop(image: ImageBitmap) {
    val scale = maxOf(size.width / image.width, size.height / image.height)
    val srcW = (size.width / scale).toInt().coerceIn(1, image.width)
    val srcH = (size.height / scale).toInt().coerceIn(1, image.height)
    drawImage(
        image,
        srcOffset = IntOffset((image.width - srcW) / 2, (image.height - srcH) / 2),
        srcSize = IntSize(srcW, srcH),
        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
    )
}

private fun DrawScope.drawCloud(origin: Offset, s: Float, color: Color) {
    drawRoundRect(
        color,
        Offset(origin.x - s * 0.9f, origin.y),
        Size(s * 1.8f, s * 0.45f),
        CornerRadius(s * 0.25f)
    )
    drawCircle(color, s * 0.42f, Offset(origin.x - s * 0.35f, origin.y + s * 0.05f))
    drawCircle(color, s * 0.55f, Offset(origin.x + s * 0.2f, origin.y - s * 0.05f))
    drawCircle(color, s * 0.32f, Offset(origin.x + s * 0.7f, origin.y + s * 0.13f))
}

private fun DrawScope.drawHill(
    color: Color,
    baseY: Float,
    amp: Float,
    freq: Float,
    phase: Float,
    wave: Boolean,
    fill: Boolean = true,
) {
    val w = size.width
    val steps = 36
    val path = Path()
    for (i in 0..steps) {
        val x = w * i / steps
        val nx = i.toFloat() / steps
        val y = if (wave) baseY + amp * 0.6f * sin(nx * TAU * freq * 2f + phase)
        else baseY + amp * sin(nx * TAU * freq / 2f + phase) - amp * 0.4f * sin(nx * TAU * freq + phase * 0.5f)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    if (fill) {
        path.lineTo(w, size.height)
        path.lineTo(0f, size.height)
        path.close()
        drawPath(path, color)
        // yuqori qirra yorug'i (clay hissi)
    } else {
        drawPath(path, color, style = Stroke(width = amp * 0.6f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawFloaters(kind: SceneFloaters, t: Float, unit: Float) {
    val w = size.width
    val h = size.height
    val n = 12
    for (i in 0 until n) {
        val speed = 2f + (i % 3)
        val rise =
            kind == SceneFloaters.Bubbles || kind == SceneFloaters.Sparkles || kind == SceneFloaters.Fireflies
        val p = (hash(i, 11) + t * speed) % 1f
        val y = if (rise) h * (1.05f - p * 1.1f) else h * (-0.05f + p * 1.1f)
        val x = w * hash(i, 12) + unit * 0.04f * sin(t * TAU * (3 + i % 4) + i)
        val r = unit * (0.008f + 0.012f * hash(i, 13))
        val fade = (1f - abs(p - 0.5f) * 2f).coerceIn(0f, 1f)
        val pos = Offset(x, y)
        when (kind) {
            SceneFloaters.Sparkles -> drawPath(
                starPath(pos, r * 1.6f, r * 0.6f, points = 4),
                Color.White.copy(alpha = 0.8f * fade)
            )

            SceneFloaters.Bubbles -> {
                drawCircle(
                    Color.White.copy(alpha = 0.55f * fade),
                    r * 1.4f,
                    pos,
                    style = Stroke(r * 0.3f)
                )
                drawCircle(
                    Color.White.copy(alpha = 0.6f * fade),
                    r * 0.35f,
                    pos + Offset(-r * 0.5f, -r * 0.5f)
                )
            }

            SceneFloaters.Snowflakes -> drawCircle(Color.White.copy(alpha = 0.9f * fade), r, pos)
            SceneFloaters.Fireflies -> {
                drawCircle(Color(0xFFFFF59D).copy(alpha = 0.25f * fade), r * 2.6f, pos)
                drawCircle(Color(0xFFFFF59D).copy(alpha = 0.9f * fade), r * 0.8f, pos)
            }

            SceneFloaters.Leaves -> rotate(t * 360f * (2 + i % 3) + i * 40f, pos) {
                drawOval(
                    Color(0xFF7BD06A).copy(alpha = 0.85f * fade),
                    Offset(x - r * 1.4f, y - r * 0.7f),
                    Size(r * 2.8f, r * 1.4f)
                )
            }

            SceneFloaters.Petals -> rotate(t * 360f * (2 + i % 3) + i * 40f, pos) {
                drawOval(
                    (if (i % 2 == 0) Color(0xFFFFB3D1) else Color.White).copy(alpha = 0.85f * fade),
                    Offset(x - r * 1.1f, y - r * 0.7f), Size(r * 2.2f, r * 1.4f),
                )
            }
        }
    }
}
