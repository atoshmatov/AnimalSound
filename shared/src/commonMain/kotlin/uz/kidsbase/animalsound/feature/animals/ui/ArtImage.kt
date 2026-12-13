package uz.kidsbase.animalsound.feature.animals.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import animalsound.shared.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import uz.kidsbase.animalsound.core.ui.EmojiImage
import uz.kidsbase.animalsound.feature.animals.domain.AnimalCategory

/**
 * Hayvonning "plastilin 3D" rasmi (`files/animal_art/<id>.png`, 512px RGBA). Fayl yo'q bo'lsa emoji ([EmojiImage]).
 * Yuklanguncha bo'sh joy (o'lcham saqlanadi).
 */
@Composable
fun AnimalArtImage(
    id: String,
    emoji: String,
    size: Dp,
    modifier: Modifier = Modifier,
    hd: Boolean = false,
    dir: String = AnimalArtCache.ANIMAL_DIR,
) {
    val key = "$dir/$id"
    val state = remember(key) { mutableStateOf(AnimalArtCache.peek(key)) }
    LaunchedEffect(key) {
        if (state.value is ArtResult.Loading) state.value = AnimalArtCache.load(key)
    }
    when (val r = state.value) {
        is ArtResult.Ready -> Image(
            bitmap = r.bitmap,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            filterQuality = FilterQuality.Medium,
            modifier = modifier.size(size),
        )
        ArtResult.Missing -> EmojiImage(emoji, size, modifier, hd = hd)
        ArtResult.Loading -> Box(modifier.size(size))
    }
}

sealed interface ArtResult {
    data object Loading : ArtResult
    data object Missing : ArtResult
    class Ready(val bitmap: ImageBitmap) : ArtResult
}

/** Dekodlangan rasmlar keshi (LRU): kalit "<dir>/<id>". Oxirgi [LIMIT] ta. */
object AnimalArtCache {
    const val ANIMAL_DIR = "animal_art"
    const val CATEGORY_DIR = "category_art"
    private const val LIMIT = 48
    private val results = LinkedHashMap<String, ArtResult>()

    fun peek(id: String): ArtResult {
        val r = results.remove(id) ?: return ArtResult.Loading
        results[id] = r
        return r
    }

    suspend fun load(id: String): ArtResult {
        val cached = peek(id)
        if (cached !is ArtResult.Loading) return cached
        val decoded = withContext(Dispatchers.Default) {
            runCatching { Res.readBytes("files/$id.png").decodeToImageBitmap() }.getOrNull()
        }
        val r = if (decoded != null) ArtResult.Ready(decoded) else ArtResult.Missing
        results[id] = r
        while (results.size > LIMIT) results.remove(results.keys.first())
        return r
    }
}

/** Toifa ikonkasi: `files/category_art/<id>.png` (384px plastilin 3D); yo'q bo'lsa toifa emoji'si. */
@Composable
fun CategoryArtImage(category: AnimalCategory, size: Dp, modifier: Modifier = Modifier) =
    AnimalArtImage(category.id, category.emoji, size, modifier, dir = AnimalArtCache.CATEGORY_DIR)
