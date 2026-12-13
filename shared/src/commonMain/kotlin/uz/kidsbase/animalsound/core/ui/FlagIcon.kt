package uz.kidsbase.animalsound.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.kidsbase.animalsound.core.i18n.AppLanguage

/** Til uchun dumaloq bayroq (Canvas, resurssiz). Emoji bayroqlardan farqli: hamma platformada bir xil va tiniq. */
@Composable
fun FlagIcon(language: AppLanguage, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    Canvas(
        modifier
            .size(size)
            .shadow(
                4.dp,
                CircleShape,
                ambientColor = Color(0x33301040),
                spotColor = Color(0x44301040)
            ),
    ) {
        val circle = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    Offset.Zero,
                    this@Canvas.size
                )
            )
        }
        clipPath(circle) {
            when (language) {
                AppLanguage.UZ -> drawUzbekistan()
                AppLanguage.RU -> drawRussia()
                AppLanguage.EN -> drawUnitedKingdom()
            }
            // yengil yaltiroq (clay uslubiga mos)
            drawOval(
                Color.White.copy(alpha = 0.22f),
                topLeft = Offset(this.size.width * 0.12f, this.size.height * 0.05f),
                size = Size(this.size.width * 0.76f, this.size.height * 0.38f),
            )
        }
        drawCircle(
            Color.White,
            radius = this.size.minDimension / 2f - 1.5.dp.toPx(),
            style = Stroke(3.dp.toPx())
        )
    }
}

/** O'zbekiston: ko'k/oq/yashil, ingichka qizil chiziqlar (10:1:10:1:10), oy va 12 yulduz. */
private fun DrawScope.drawUzbekistan() {
    val w = size.width
    val h = size.height
    val unit = h / 32f
    val blue = Color(0xFF0099B5)
    val red = Color(0xFFCE1126)
    val green = Color(0xFF1EB53A)
    drawRect(blue, Offset.Zero, Size(w, unit * 10))
    drawRect(red, Offset(0f, unit * 10), Size(w, unit * 1))
    drawRect(Color.White, Offset(0f, unit * 11), Size(w, unit * 10))
    drawRect(red, Offset(0f, unit * 21), Size(w, unit * 1))
    drawRect(green, Offset(0f, unit * 22), Size(w, unit * 10))
    // Oy (yarim oy): oq doira ustidan ko'k doira
    val moonC = Offset(w * 0.3f, unit * 5.6f)
    val moonR = unit * 2.9f
    drawCircle(Color.White, moonR, moonC)
    drawCircle(blue, moonR * 0.86f, moonC + Offset(moonR * 0.42f, 0f))
    // 12 yulduz: 3 qator (3, 4, 5), o'ngga tekislangan
    val starR = unit * 0.72f
    val dx = unit * 1.95f
    val rows = listOf(3, 4, 5)
    val right = w * 0.8f
    rows.forEachIndexed { r, count ->
        val y = unit * (3.3f + r * 2.25f)
        for (i in 0 until count) {
            val x = right - (count - 1 - i) * dx
            drawPath(starPath(Offset(x, y), starR, starR * 0.42f), Color.White)
        }
    }
}

/** Rossiya: oq / ko'k / qizil teng uchdan bir. */
private fun DrawScope.drawRussia() {
    val w = size.width
    val third = size.height / 3f
    drawRect(Color.White, Offset.Zero, Size(w, third))
    drawRect(Color(0xFF0039A6), Offset(0f, third), Size(w, third))
    drawRect(Color(0xFFD52B1E), Offset(0f, third * 2), Size(w, third + 1f))
}

/** Buyuk Britaniya (Union Jack), dumaloq kesimga moslangan. */
private fun DrawScope.drawUnitedKingdom() {
    val w = size.width
    val h = size.height
    val blue = Color(0xFF012169)
    val red = Color(0xFFC8102E)
    drawRect(blue)
    val diag = w * 0.2f
    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), diag)
    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), diag)
    // Qizil diagonallar (soat yo'nalishi bo'yicha siljigan: haqiqiy bayroqdagi counterchange)
    val off = w * 0.035f
    drawLine(red, Offset(0f - off, 0f + off), Offset(w / 2f - off, h / 2f + off), diag * 0.33f)
    drawLine(red, Offset(w / 2f + off, h / 2f - off), Offset(w + off, h - off), diag * 0.33f)
    drawLine(red, Offset(w + off, 0f + off), Offset(w / 2f + off, h / 2f + off), diag * 0.33f)
    drawLine(red, Offset(w / 2f - off, h / 2f - off), Offset(0f - off, h - off), diag * 0.33f)
    val cross = w * 0.3f
    drawRect(Color.White, Offset(w / 2f - cross / 2f, 0f), Size(cross, h))
    drawRect(Color.White, Offset(0f, h / 2f - cross / 2f), Size(w, cross))
    val rc = w * 0.18f
    drawRect(red, Offset(w / 2f - rc / 2f, 0f), Size(rc, h))
    drawRect(red, Offset(0f, h / 2f - rc / 2f), Size(w, rc))
}
