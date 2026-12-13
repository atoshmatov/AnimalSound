package uz.kidsbase.animalsound.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import animalsound.shared.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

/**
 * Fon rasmlari (plastilin 3D): `files/bg/<name>.webp`. Toifa kartalari `card_<categoryId>`, ekranlar
 * `screen_<nom>`. Fayl yo'q bo'lsa `null` (chaqiruvchi chizilgan sahna fallback'iga qaytadi).
 */
object Backdrops {
    private const val LIMIT = 20
    private val cache = LinkedHashMap<String, ImageBitmap?>()

    fun peek(name: String): ImageBitmap? = cache[name]

    suspend fun load(name: String): ImageBitmap? {
        if (cache.containsKey(name)) return cache[name]
        val decoded = withContext(Dispatchers.Default) {
            runCatching { Res.readBytes("files/bg/$name.webp").decodeToImageBitmap() }.getOrNull()
        }
        cache[name] = decoded
        while (cache.size > LIMIT) cache.remove(cache.keys.first())
        return decoded
    }
}

/** [name] bo'yicha fon rasmi; yuklanguncha yoki fayl bo'lmasa `null`. */
@Composable
fun rememberBackdrop(name: String?): ImageBitmap? {
    if (name == null) return null
    var bitmap by remember(name) { mutableStateOf(Backdrops.peek(name)) }
    LaunchedEffect(name) { if (bitmap == null) bitmap = Backdrops.load(name) }
    return bitmap
}
