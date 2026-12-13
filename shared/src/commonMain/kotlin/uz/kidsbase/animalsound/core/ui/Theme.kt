package uz.kidsbase.animalsound.core.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import animalsound.shared.generated.resources.Res
import animalsound.shared.generated.resources.nunito_black
import animalsound.shared.generated.resources.nunito_bold
import animalsound.shared.generated.resources.nunito_extrabold
import org.jetbrains.compose.resources.Font

/**
 * Dizayn tokenlari: "clay/sticker" uslubi. To'yingan, lekin uyg'un palitra.
 * Boshqa bolalar ilovalariga nusxalanadi: faqat shu fayldagi qiymatlar almashtiriladi.
 */
object KidsColors {
    val Sun = Color(0xFFFFC53D)
    val Orange = Color(0xFFFF8A3D)
    val Tomato = Color(0xFFFF5F57)
    val Berry = Color(0xFFFF6FA8)
    val Grape = Color(0xFF9D7BFF)
    val Sky = Color(0xFF3DB5FF)
    val Teal = Color(0xFF2ECFB5)
    val Grass = Color(0xFF63CF52)
    val Leaf = Color(0xFF3FAE5A)
    val Cream = Color(0xFFFFF6E3)
    val Paper = Color(0xFFFFFDF7)

    /** Asosiy matn rangi: qora emas, iliq to'q binafsha-jigarrang (yumshoq, kontrast >= 10:1). */
    val Ink = Color(0xFF3A2747)
    val InkSoft = Color(0xFF6B5878)

    /** Umumiy kartochka palitrasi (sahna bo'lmagan joylar uchun). */
    val CardPalette = listOf(Sun, Orange, Sky, Grass, Berry, Grape, Teal, Tomato)
}

/** Rangni qorong'ilashtirish/yoritish (clay qatlamlari uchun). */
fun Color.darken(fraction: Float): Color = lerp(this, Color(0xFF2A1636), fraction)
fun Color.lighten(fraction: Float): Color = lerp(this, Color.White, fraction)

object KidsDimens {
    /** Eng kichik bosish maydoni (talab: >= 56dp). */
    val MinTouch = 64.dp
    val SpaceXs = 4.dp
    val SpaceS = 8.dp
    val SpaceM = 12.dp
    val SpaceL = 16.dp
    val SpaceXl = 24.dp
    val SpaceXxl = 32.dp

    /** Clay tugma "qalinligi": bosilganda yuz shu masofaga pastga tushadi. */
    val Depth = 6.dp
    val DepthLarge = 8.dp
    val Outline = 2.5.dp
}

/** Turli "organik" burchakli shakllar: kartochkalar bir xil ko'rinmasligi uchun. */
@Immutable
object KidsShapes {
    val Pill = RoundedCornerShape(percent = 50)
    val Panel = RoundedCornerShape(32.dp)
    val Small = RoundedCornerShape(18.dp)
    val Blobs = listOf(
        RoundedCornerShape(
            topStart = 36.dp,
            topEnd = 26.dp,
            bottomEnd = 34.dp,
            bottomStart = 24.dp
        ),
        RoundedCornerShape(
            topStart = 26.dp,
            topEnd = 38.dp,
            bottomEnd = 24.dp,
            bottomStart = 34.dp
        ),
        RoundedCornerShape(
            topStart = 32.dp,
            topEnd = 32.dp,
            bottomEnd = 26.dp,
            bottomStart = 26.dp
        ),
        RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 30.dp,
            bottomEnd = 38.dp,
            bottomStart = 30.dp
        ),
    )
}

private val KidsColorScheme = lightColorScheme(
    primary = KidsColors.Orange,
    onPrimary = Color.White,
    secondary = KidsColors.Sky,
    onSecondary = Color.White,
    tertiary = KidsColors.Grass,
    background = KidsColors.Cream,
    onBackground = KidsColors.Ink,
    surface = KidsColors.Paper,
    onSurface = KidsColors.Ink,
    onSurfaceVariant = KidsColors.InkSoft,
    primaryContainer = KidsColors.Sun,
    onPrimaryContainer = KidsColors.Ink,
    error = KidsColors.Tomato,
)

private val MaterialShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
)

/** Yumaloq, qalin bolalarbop shrift: Nunito (OFL, lotin + kirill). */
@Composable
fun kidsFontFamily(): FontFamily {
    val bold = Font(Res.font.nunito_bold, FontWeight.Bold)
    val extra = Font(Res.font.nunito_extrabold, FontWeight.ExtraBold)
    val black = Font(Res.font.nunito_black, FontWeight.Black)
    return remember(bold, extra, black) { FontFamily(bold, extra, black) }
}

private fun kidsTypography(family: FontFamily): Typography {
    fun style(size: Int, weight: FontWeight, line: Float = 1.2f, tracking: Float = 0f) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (size * line).sp,
        letterSpacing = tracking.sp,
    )
    return Typography(
        displayLarge = style(56, FontWeight.Black, 1.1f, -1f),
        displayMedium = style(46, FontWeight.Black, 1.1f, -0.8f),
        displaySmall = style(38, FontWeight.Black, 1.12f, -0.6f),
        headlineLarge = style(32, FontWeight.Black, 1.15f, -0.4f),
        headlineMedium = style(28, FontWeight.ExtraBold, 1.18f, -0.3f),
        headlineSmall = style(24, FontWeight.ExtraBold, 1.2f, -0.2f),
        titleLarge = style(22, FontWeight.ExtraBold, 1.25f),
        titleMedium = style(19, FontWeight.ExtraBold, 1.3f, 0.1f),
        titleSmall = style(16, FontWeight.ExtraBold, 1.3f, 0.1f),
        bodyLarge = style(18, FontWeight.Bold, 1.45f, 0.15f),
        bodyMedium = style(16, FontWeight.Bold, 1.45f, 0.15f),
        bodySmall = style(14, FontWeight.Bold, 1.45f, 0.2f),
        labelLarge = style(18, FontWeight.ExtraBold, 1.2f, 0.2f),
        labelMedium = style(15, FontWeight.ExtraBold, 1.2f, 0.3f),
        labelSmall = style(13, FontWeight.ExtraBold, 1.2f, 0.4f),
    )
}

@Composable
fun KidsTheme(content: @Composable () -> Unit) {
    val family = kidsFontFamily()
    val typography = remember(family) { kidsTypography(family) }
    MaterialTheme(
        colorScheme = KidsColorScheme,
        shapes = MaterialShapes,
        typography = typography,
        content = content
    )
}
