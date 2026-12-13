package uz.kidsbase.animalsound.core.parental

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import animalsound.shared.generated.resources.Res
import animalsound.shared.generated.resources.gate_cancel
import animalsound.shared.generated.resources.gate_ok
import animalsound.shared.generated.resources.gate_question
import animalsound.shared.generated.resources.gate_title
import animalsound.shared.generated.resources.gate_wrong
import org.jetbrains.compose.resources.stringResource
import uz.kidsbase.animalsound.core.ui.ChunkyButton
import uz.kidsbase.animalsound.core.ui.ClaySurface
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.core.ui.KidsDialog
import uz.kidsbase.animalsound.core.ui.KidsIcon
import uz.kidsbase.animalsound.core.ui.KidsIconView
import uz.kidsbase.animalsound.core.ui.KidsShapes
import uz.kidsbase.animalsound.core.ui.darken
import uz.kidsbase.animalsound.core.ui.gentleShake
import kotlin.random.Random

/** Oddiy matematik savol: bolalar yecha olmaydigan, kattalar uchun oson. */
data class GateChallenge(val a: Int, val b: Int) {
    val answer: Int get() = a + b

    fun isCorrect(input: String): Boolean = input.trim().toIntOrNull() == answer

    companion object {
        fun random(random: Random = Random.Default) =
            GateChallenge(random.nextInt(11, 30), random.nextInt(11, 30))
    }
}

/**
 * Sozlamalar, premium va tashqi havolalar oldidan chaqiriladi.
 * O'z raqam klaviaturasi bilan (tizim klaviaturasi dialogni siljitmaydi, Android/iOS da bir xil).
 */
@Composable
fun ParentalGateDialog(onPassed: () -> Unit, onDismiss: () -> Unit) {
    val challenge = remember { GateChallenge.random() }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var wrongTick by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(wrongTick) { if (wrongTick > 0) shake.gentleShake(16f) }

    KidsDialog(onDismissRequest = onDismiss) {
        Text(
            stringResource(Res.string.gate_title),
            style = MaterialTheme.typography.titleLarge,
            color = KidsColors.InkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(Res.string.gate_question, challenge.a, challenge.b),
            style = MaterialTheme.typography.displaySmall,
            color = KidsColors.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        )
        // Kiritilgan javob
        Box(
            Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth()
                .height(64.dp)
                .graphicsLayer { translationX = shake.value.dp.toPx() }
                .clip(KidsShapes.Small)
                .background(if (wrong) KidsColors.Tomato.copy(alpha = 0.12f) else Color(0xFFF3EEF6)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                input.ifEmpty { "?" },
                style = MaterialTheme.typography.headlineLarge,
                color = if (input.isEmpty()) KidsColors.InkSoft.copy(alpha = 0.4f) else KidsColors.Ink,
            )
        }
        if (wrong) {
            Text(
                stringResource(Res.string.gate_wrong),
                style = MaterialTheme.typography.bodyMedium,
                color = KidsColors.Tomato.darken(0.15f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
        }
        NumberPad(
            onDigit = { d ->
                if (input.length < 3) {
                    input += d; wrong = false
                }
            },
            onBackspace = { input = input.dropLast(1); wrong = false },
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChunkyButton(
                stringResource(Res.string.gate_cancel), onDismiss, Modifier.weight(1f),
                color = Color(0xFFF3EEF6), contentColor = KidsColors.Ink,
            )
            ChunkyButton(
                stringResource(Res.string.gate_ok),
                {
                    if (challenge.isCorrect(input)) onPassed() else {
                        wrong = true; wrongTick++; input = ""
                    }
                },
                Modifier.weight(1f),
                color = KidsColors.Grass.darken(0.12f),
            )
        }
    }
}

@Composable
private fun NumberPad(onDigit: (Char) -> Unit, onBackspace: () -> Unit) {
    val rows = listOf("123", "456", "789")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { d -> PadKey(Modifier.weight(1f), { onDigit(d) }) { PadDigit(d) } }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f))
            PadKey(Modifier.weight(1f), { onDigit('0') }) { PadDigit('0') }
            PadKey(
                Modifier.weight(1f).semantics { contentDescription = "⌫" },
                onBackspace,
                color = KidsColors.Sky
            ) {
                KidsIconView(KidsIcon.Backspace, Modifier.fillMaxSize().padding(14.dp))
            }
        }
    }
}

@Composable
private fun PadDigit(d: Char) {
    Text(d.toString(), style = MaterialTheme.typography.headlineMedium, color = KidsColors.Ink)
}

@Composable
private fun PadKey(
    modifier: Modifier,
    onClick: () -> Unit,
    color: Color = KidsColors.Paper,
    content: @Composable () -> Unit
) {
    ClaySurface(
        color,
        KidsShapes.Small,
        depth = 4.dp,
        onClick = onClick,
        modifier = modifier.height(60.dp)
    ) { content() }
}
