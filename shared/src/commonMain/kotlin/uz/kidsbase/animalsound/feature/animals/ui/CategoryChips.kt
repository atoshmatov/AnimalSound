package uz.kidsbase.animalsound.feature.animals.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.kidsbase.animalsound.core.i18n.AppLanguage
import uz.kidsbase.animalsound.core.ui.ClaySurface
import uz.kidsbase.animalsound.core.ui.EmojiImage
import uz.kidsbase.animalsound.core.ui.KidsColors
import uz.kidsbase.animalsound.core.ui.KidsShapes
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory

/**
 * Gorizontal toifa chiplari: [allLabel] + har toifa (emoji, nomi, toifa rangi). Tanlangani kattaroq va to'qroq
 * (spring).
 */
@Composable
fun CategoryChipRow(
    categories: List<AnimalCategory>,
    selected: AnimalCategory?,
    language: AppLanguage,
    allLabel: String,
    onSelect: (AnimalCategory?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item(key = "all") {
            CategoryChip(
                label = allLabel, category = null, color = KidsColors.Grape,
                selected = selected == null, onClick = { onSelect(null) },
            )
        }
        items(categories, key = { it.id }) { cat ->
            CategoryChip(
                label = cat.names.forLanguage(language),
                category = cat,
                color = Color(cat.colorArgb),
                selected = cat == selected,
                onClick = { onSelect(cat) },
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    category: AnimalCategory?,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        if (selected) 1.1f else 0.94f,
        spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "chipScale",
    )
    Box(Modifier.padding(vertical = 8.dp).graphicsLayer { scaleX = scale; scaleY = scale }) {
        ClaySurface(
            // tanlangan: to'liq to'q rang; tanlanmagan: oqartirilgan
            color = if (selected) color else lerpWhite(color, 0.55f),
            shape = KidsShapes.Pill,
            depth = if (selected) 3.dp else 5.dp,
            onClick = onClick,
            role = Role.Tab,
            modifier = Modifier.heightIn(min = 48.dp).semantics { this.selected = selected },
        ) {
            Row(
                Modifier.padding(start = 8.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (category != null) CategoryArtImage(category, size = 32.dp)
                else EmojiImage("🐾", size = 28.dp)
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else KidsColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun lerpWhite(c: Color, t: Float): Color =
    Color(c.red + (1f - c.red) * t, c.green + (1f - c.green) * t, c.blue + (1f - c.blue) * t, 1f)
