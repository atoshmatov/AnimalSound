package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Qalin, katta tutqichli slider (0..1). Barmoq bilan oson tortiladi, bosish maydoni 64dp. */
@Composable
fun ChunkySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = KidsColors.Sky,
    knobSize: Dp = 44.dp,
) {
    val onChange by rememberUpdatedState(onValueChange)
    BoxWithConstraints(
        modifier
            .height(KidsDimens.MinTouch)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
                setProgress { onChange(it.coerceIn(0f, 1f)); true }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val knobPx = with(androidx.compose.ui.platform.LocalDensity.current) { knobSize.toPx() }
        fun toValue(x: Float) = ((x - knobPx / 2) / (widthPx - knobPx)).coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)
        Box(
            Modifier
                .fillMaxWidth()
                .height(KidsDimens.MinTouch)
                .pointerInput(widthPx) {
                    detectTapGestures { onChange(toValue(it.x)) }
                }
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume(); onChange(
                        toValue(
                            change.position.x
                        )
                    )
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            // Botiq trek
            Box(
                Modifier.fillMaxWidth().height(22.dp).padding(horizontal = 4.dp)
                    .clip(KidsShapes.Pill)
                    .background(Color(0xFFE9E1EE)),
            ) {
                Box(
                    Modifier.fillMaxHeight().fillMaxWidth(v.coerceAtLeast(0.06f))
                        .clip(KidsShapes.Pill)
                        .background(Brush.verticalGradient(listOf(color.lighten(0.25f), color))),
                )
            }
            val offsetDp =
                with(androidx.compose.ui.platform.LocalDensity.current) { (v * (widthPx - knobPx)).toDp() }
            ClaySurface(
                color = KidsColors.Paper,
                shape = CircleShape,
                depth = 4.dp,
                modifier = Modifier.offset(x = offsetDp).clayCircleSize(knobSize, 4.dp),
            ) {
                Box(Modifier.size(knobSize * 0.36f).clip(CircleShape).background(color))
            }
        }
    }
}

/**
 * Bolalar uslubidagi dialog: clay panel, "pop" bilan paydo bo'ladi.
 * Platforma dialogi ustida (Android va iOS da bir xil).
 */
@Composable
fun KidsDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = KidsColors.Paper,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val appear = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            appear.animateTo(
                1f,
                spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
            ClaySurface(
                color = color,
                shape = KidsShapes.Panel,
                depth = KidsDimens.DepthLarge,
                modifier = modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = 0.8f + 0.2f * appear.value
                        scaleX = s; scaleY = s
                        alpha = appear.value.coerceIn(0f, 1f)
                    },
            ) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp), content = content)
            }
        }
    }
}

/** Noto'g'ri javob uchun yumshoq (qo'rqitmaydigan) silkinish. */
suspend fun Animatable<Float, androidx.compose.animation.core.AnimationVector1D>.gentleShake(
    amplitude: Float = 14f
) {
    for (x in listOf(
        -amplitude,
        amplitude,
        -amplitude * 0.6f,
        amplitude * 0.6f,
        -amplitude * 0.25f,
        0f
    )) {
        animateTo(x, tween(55))
    }
}
