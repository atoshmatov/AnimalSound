package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Floating TopBar balandligi (status bar insetsiz). */
val KidsTopBarHeight: Dp = 76.dp

/** Kontent TopBar ostidan boshlanishi uchun yuqori joy: status bar + TopBar. */
@Composable
fun topBarContentPadding(extra: Dp = 0.dp): Dp =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Top).asPaddingValues()
        .calculateTopPadding() + KidsTopBarHeight + extra

/**
 * Hamma ekranlar uchun yagona suzuvchi (floating) TopBar. Kontent ustida turadi, kontent uning
 * ostidan scroll bo'lib o'tadi. Status bar insetlarini o'zi hisobga oladi.
 *
 * @param collapse 0 = kontent tepada (fon shaffof, sarlavha katta), 1 = kontent ostida (yarim shaffof
 * "glass" fon paydo bo'ladi, sarlavha kichrayadi). Draw/layer fazasida o'qiladi: scroll recomposition qilmaydi.
 */
@Composable
fun KidsTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    collapse: () -> Float = { 0f },
    scrimColor: Color = Color.White,
    leading: @Composable RowScope.() -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {},
) {
    // Scroll boshida fon yo'q; scroll boshlanganda yengil fade silliq paydo bo'ladi (max ~0.3 alpha),
    // kontent ostidan ko'rinib turadi. Tugmalar o'zi alohida glass doira.
    val scrolled by remember { derivedStateOf { collapse() > 0.02f } }
    val scrim by animateFloatAsState(if (scrolled) 1f else 0f, tween(280), label = "topBarScrim")
    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val c = scrim
                if (c > 0f) {
                    drawRect(
                        Brush.verticalGradient(
                            0f to scrimColor.copy(alpha = 0.32f * c),
                            0.6f to scrimColor.copy(alpha = 0.18f * c),
                            1f to scrimColor.copy(alpha = 0f),
                        ),
                    )
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        Row(
            Modifier.fillMaxWidth().height(KidsTopBarHeight).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            leading()
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (title != null) {
                    AutoSizeStickerText(
                        title,
                        style = titleStyle,
                        strokeWidth = 6.dp,
                        modifier = Modifier
                            .semantics { heading() }
                            .graphicsLayer {
                                val c = collapse().coerceIn(0f, 1f)
                                val s = 1f - 0.12f * c
                                scaleX = s; scaleY = s
                                transformOrigin =
                                    androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                            },
                    )
                }
            }
            trailing()
        }
    }
}

/**
 * TopBar'dagi barcha tugma/belgilar uchun yagona o'lchamlar va uslub tokenlari.
 * Back, Close, Quiz, Settings va yulduzcha hisoblagichi shu orqali chiziladi; hammasi
 * Home'dagi kartalar/katta tugmalar bilan bir xil "clay" 3D tizimida (ClaySurface).
 */
object KidsTopBarTokens {
    /** Tugma yuzi diametri (va pill balandligi); qalinlik bilan birga bosish maydoni >= 56dp. */
    val ButtonSize: Dp = 56.dp
    /** Tugma ichidagi ikonka (ikonka/yulduz kontent maydoni). */
    val IconSize: Dp = 28.dp
    /** Mascot (hayvon rasmi) o'lchami. */
    val MascotSize: Dp = 40.dp
    /** Mascot sariq clay "tanga" yuzi diametri. */
    val MascotCoinSize: Dp = 50.dp
    /** Ikonka rangi: to'q rangli yuz ustida oq (hayvon kartalaridagi kabi). */
    val IconTint: Color = Color.White
    /** Rang rollari (KidsColors paletasidan): hayvon kartalari kabi to'yingan yuz. */
    val BackFace: Color = KidsColors.Grass
    val QuizFace: Color = KidsColors.Sky
    val SettingsFace: Color = KidsColors.Grape
    val StarFace: Color = KidsColors.Sun
    /** Clay qalinligi (pastki qirra): hayvon kartasi bilan bir xil 7dp. */
    val Depth: Dp = 7.dp
}

/**
 * Duolingo uslubidagi clay yumaloq tugma (TopBar uchun): 56dp to'yingan rangli yuz ([color]), qalin to'q
 * pastki "ledge", yuqori gloss, soya, press'da yuz botadi (ClaySurface, hayvon kartasi bilan bir xil), oq 28dp ikonka.
 * Maxsus kontent (masalan yulduz) [content] orqali beriladi, u ham 28dp maydonda.
 */
@Composable
fun ClayIconButton(
    icon: KidsIcon,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = KidsTopBarTokens.BackFace,
    tint: Color = KidsTopBarTokens.IconTint,
    content: (@Composable () -> Unit)? = null,
) {
    ClaySurface(
        color = color,
        shape = CircleShape,
        depth = KidsTopBarTokens.Depth,
        onClick = onClick,
        modifier = modifier
            .clayCircleSize(KidsTopBarTokens.ButtonSize, KidsTopBarTokens.Depth)
            .semantics { this.contentDescription = contentDescription },
    ) {
        if (content != null) content()
        else if (icon == KidsIcon.Star) StarIcon(filled = true, size = KidsTopBarTokens.IconSize + 4.dp, animate = false)
        else KidsIconView(
            icon,
            Modifier.size(KidsTopBarTokens.IconSize),
            tint = tint,
        )
    }
}

/** Mascot: sariq clay "tanga" (bosilmaydi), ichida hayvon rasmi. Home chap burchagida. */
@Composable
fun ClayCoin(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    ClaySurface(
        color = KidsColors.Sun,
        shape = CircleShape,
        depth = 5.dp,
        modifier = modifier.clayCircleSize(KidsTopBarTokens.MascotCoinSize, 5.dp),
    ) { content() }
}
