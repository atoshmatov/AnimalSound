package uz.kidsbase.animalsound.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import animalsound.shared.generated.resources.Res
import animalsound.shared.generated.resources.audio_mode
import animalsound.shared.generated.resources.audio_mode_name
import animalsound.shared.generated.resources.audio_mode_name_sound
import animalsound.shared.generated.resources.audio_mode_sound
import animalsound.shared.generated.resources.cd_back
import animalsound.shared.generated.resources.language
import animalsound.shared.generated.resources.settings_title
import animalsound.shared.generated.resources.volume
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uz.kidsbase.animalsound.core.audio.AudioMode
import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.core.ui.ChunkySlider
import uz.kidsbase.animalsound.core.ui.ClaySurface
import uz.kidsbase.animalsound.core.ui.EmojiImage
import uz.kidsbase.animalsound.core.ui.FlagIcon
import uz.kidsbase.animalsound.core.ui.ClayIconButton
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.core.ui.KidsDimens
import uz.kidsbase.animalsound.core.ui.KidsIcon
import uz.kidsbase.animalsound.core.ui.KidsIconView
import uz.kidsbase.animalsound.core.ui.KidsScenes
import uz.kidsbase.animalsound.core.ui.KidsShapes
import uz.kidsbase.animalsound.core.ui.KidsTopBar
import uz.kidsbase.animalsound.core.ui.SceneBackground
import uz.kidsbase.animalsound.core.ui.StarIcon
import uz.kidsbase.animalsound.core.ui.clayCircleSize
import uz.kidsbase.animalsound.core.ui.topBarContentPadding

/** To'g'ridan-to'g'ri ochiladi. Parental gate vaqtincha o'chirilgan (docs/ARCHITECTURE.md). */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        // Ota-onalar ekrani: sokin, harakatsiz fon
        SceneBackground(
            KidsScenes.Polar,
            Modifier.fillMaxSize(),
            animated = false,
            groundLevel = 0.9f,
            backdrop = "screen_calm",
        )
        val scroll = rememberScrollState()
        val collapseRange = with(LocalDensity.current) { 80.dp.toPx() }
        // Scroll viewport butun ekranni egallaydi (pastki inset TASHQARIDA emas): kontent navigation bar
        // ostigacha tekis scroll bo'ladi, inset ichki padding sifatida faqat oxirgi elementdan keyin qo'shiladi.
        // Aks holda viewport nav bar ustida tugab, kontent o'sha chiziqda kesilib qolardi.
        Column(
            Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .verticalScroll(scroll)
                .padding(top = topBarContentPadding(extra = 4.dp))
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Section(
                    stringResource(Res.string.language),
                    KidsIcon.Question,
                    KidsColors.Sky,
                    showIcon = false,
                    emoji = "🌍"
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            LanguageTile(
                                lang,
                                selected = lang == state.language,
                                Modifier.weight(1f)
                            ) {
                                viewModel.onIntent(SettingsIntent.SetLanguage(lang))
                            }
                        }
                    }
                }

                Section(stringResource(Res.string.volume), KidsIcon.Speaker, KidsColors.Teal) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KidsIconView(
                            KidsIcon.Speaker,
                            Modifier.size(24.dp),
                            tint = KidsColors.InkSoft.copy(alpha = 0.6f)
                        )
                        ChunkySlider(
                            value = state.volume,
                            onValueChange = { viewModel.onIntent(SettingsIntent.SetVolume(it)) },
                            color = KidsColors.Teal,
                            modifier = Modifier.weight(1f),
                        )
                        KidsIconView(
                            KidsIcon.Speaker,
                            Modifier.size(34.dp),
                            tint = KidsColors.InkSoft
                        )
                    }
                }

                Section(stringResource(Res.string.audio_mode), KidsIcon.Speaker, KidsColors.Berry) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            AudioMode.NAME_ONLY to stringResource(Res.string.audio_mode_name),
                            AudioMode.NAME_AND_SOUND to stringResource(Res.string.audio_mode_name_sound),
                            AudioMode.SOUND_ONLY to stringResource(Res.string.audio_mode_sound),
                        ).forEach { (mode, label) ->
                            AudioModeTile(
                                label,
                                selected = mode == state.audioMode,
                                Modifier.weight(1f)
                            ) {
                                viewModel.onIntent(SettingsIntent.SetAudioMode(mode))
                            }
                        }
                    }
                }
            }
        }
        KidsTopBar(
            title = stringResource(Res.string.settings_title),
            collapse = { scroll.value / collapseRange },
            leading = {
                ClayIconButton(
                    KidsIcon.Back,
                    stringResource(Res.string.cd_back),
                    onBack
                )
            },
        )
    }

}

@Composable
private fun Section(
    title: String,
    icon: KidsIcon,
    iconColor: Color,
    showIcon: Boolean = true,
    emoji: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ClaySurface(
        KidsColors.Paper,
        KidsShapes.Panel,
        depth = KidsDimens.Depth,
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopStart
    ) {
        Column(
            Modifier.fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClaySurface(
                    iconColor,
                    CircleShape,
                    depth = 3.dp,
                    modifier = Modifier.clayCircleSize(38.dp, 3.dp)
                ) {
                    when {
                        emoji != null && !showIcon -> EmojiImage(emoji, size = 24.dp)
                        icon == KidsIcon.Star -> StarIcon(
                            filled = true,
                            size = 28.dp,
                            animate = false,
                            modifier = Modifier.fillMaxSize().padding(3.dp)
                        )

                        else -> KidsIconView(icon, Modifier.fillMaxSize().padding(8.dp))
                    }
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = KidsColors.Ink)
            }
            content()
        }
    }
}

@Composable
private fun AudioModeTile(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        if (selected) 1.05f else 1f,
        spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow),
        label = "audioModeScale",
    )
    Box(modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
        ClaySurface(
            color = if (selected) KidsColors.Sun else Color(0xFFF3EEF6),
            shape = KidsShapes.Small,
            depth = if (selected) 3.dp else 5.dp,
            onClick = onClick,
            role = Role.RadioButton,
            modifier = Modifier.fillMaxWidth().height(KidsDimens.MinTouch + 14.dp)
                .semantics { this.selected = selected },
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = KidsColors.Ink,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}

@Composable
private fun LanguageTile(
    language: AppLanguage,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        if (selected) 1.06f else 1f,
        spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow),
        label = "langScale",
    )
    Box(modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
        ClaySurface(
            color = if (selected) KidsColors.Sun else Color(0xFFF3EEF6),
            shape = KidsShapes.Small,
            depth = if (selected) 3.dp else 5.dp,
            onClick = onClick,
            role = Role.RadioButton,
            modifier = Modifier.fillMaxWidth().height(KidsDimens.MinTouch + 50.dp)
                .semantics { this.selected = selected },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                modifier = Modifier.padding(6.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (selected) {
                        Box(Modifier.size(60.dp).border(3.dp, Color.White, CircleShape))
                    }
                    FlagIcon(language, size = 50.dp)
                }
                Text(
                    language.nativeName,
                    style = MaterialTheme.typography.labelLarge,
                    color = KidsColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        // Faqat scale (fade yo'q): alpha offscreen qatlam yaratib, belgining clay soyasini chegarada kesib qo'yardi.
        AnimatedVisibility(
            visible = selected,
            enter = scaleIn(spring(dampingRatio = 0.4f)),
            exit = scaleOut(),
            modifier = Modifier.align(Alignment.TopEnd)
                .graphicsLayer { translationX = 6.dp.toPx(); translationY = (-6).dp.toPx() },
        ) {
            ClaySurface(
                KidsColors.Grass,
                CircleShape,
                depth = 3.dp,
                modifier = Modifier.clayCircleSize(28.dp, 3.dp)
            ) {
                KidsIconView(KidsIcon.Check, Modifier.fillMaxSize().padding(6.dp))
            }
        }
    }
}
