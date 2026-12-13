package uz.kidsbase.animalsound.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import animalsound.shared.generated.resources.Res
import animalsound.shared.generated.resources.app_name
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import uz.kidsbase.animalsound.core.ui.ClaySurface
import uz.kidsbase.animalsound.core.ui.EmojiImage
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.core.ui.KidsScenes
import uz.kidsbase.animalsound.core.ui.ParticleBurst
import uz.kidsbase.animalsound.core.ui.SceneBackground
import uz.kidsbase.animalsound.core.ui.StickerText
import uz.kidsbase.animalsound.feature.animals.ui.AnimalArtImage
import uz.kidsbase.animalsound.core.ui.clayCircleSize

private data class Friend(val id: String, val emoji: String, val color: Color, val tilt: Float)

private val Friends = listOf(
    Friend("cow", "🐮", KidsColors.Sky, -10f),
    Friend("dog", "🐶", KidsColors.Berry, 0f),
    Friend("cat", "🐱", KidsColors.Grass, 10f),
)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val finish by rememberUpdatedState(onFinished)
    // Audio/TTS'ni background'da oldindan isitamiz: hayvon ekraniga birinchi kirishda main thread qotmasin.
    val speaker: uz.kidsbase.animalsound.core.audio.NameSpeaker = org.koin.compose.koinInject()
    LaunchedEffect(Unit) { speaker.warmUp() }
    val logo = remember { Animatable(0f) }
    val friends = remember { List(Friends.size) { Animatable(0f) } }
    val title = remember { Animatable(0f) }
    var burst by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        launch { logo.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow)) }
        delay(260)
        burst = 1
        friends.forEachIndexed { i, a ->
            launch {
                delay(110L * i)
                a.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
            }
        }
        delay(320)
        title.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow))
        delay(900)
        finish()
    }

    Box(Modifier.fillMaxSize()) {
        SceneBackground(KidsScenes.Meadow, Modifier.fillMaxSize(), groundLevel = 0.8f, backdrop = "screen_meadow")
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
        ) {
            Box(contentAlignment = Alignment.Center) {
                ClaySurface(
                    KidsColors.Sun, CircleShape, depth = 10.dp,
                    modifier = Modifier.clayCircleSize(156.dp, 10.dp).graphicsLayer {
                        val v = logo.value
                        scaleX = v; scaleY = v
                        rotationZ = (1f - v) * -40f
                    },
                ) {
                    AnimalArtImage("lion", "🦁", size = 120.dp)
                }
                ParticleBurst(burst, Modifier.size(320.dp), origin = Offset(0.5f, 0.5f), count = 18)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Friends.forEachIndexed { i, f ->
                    ClaySurface(
                        f.color, CircleShape,
                        modifier = Modifier.clayCircleSize(74.dp).graphicsLayer {
                            val v = friends[i].value
                            scaleX = v; scaleY = v
                            translationY = (1f - v) * 40.dp.toPx()
                            rotationZ = f.tilt * v
                        },
                    ) {
                        AnimalArtImage(f.id, f.emoji, size = 56.dp)
                    }
                }
            }
            StickerText(
                stringResource(Res.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                strokeWidth = 10.dp,
                maxLines = 2,
                modifier = Modifier.graphicsLayer {
                    val v = title.value
                    alpha = v.coerceIn(0f, 1f)
                    translationY = (1f - v) * 30.dp.toPx()
                    scaleX = 0.85f + 0.15f * v; scaleY = 0.85f + 0.15f * v
                },
            )
        }
    }
}
