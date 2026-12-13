package uz.kidsbase.animalsound.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import animalsound.shared.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

/**
 * Emoji'ni ilovaga qo'shilgan Noto Emoji PNG (composeResources/files/emoji/<hex>.png) bilan chizadi:
 * Android va iOS'da AYNAN bir xil ko'rinadi. Fayllar: `tools/fetch_emoji.py`.
 *
 * Yuklanguncha bo'sh joy (o'lcham saqlanadi, sakramaydi); fayl topilmasa tizim emojisi ([Text]).
 * Dekoratsiya: [contentDescription] bo'sh bo'lsa accessibility daraxtidan chiqariladi.
 *
 * @param size emoji kvadratining tomoni (animatsiya modifier'lari tashqaridan [modifier] bilan beriladi).
 */
@Composable
fun EmojiImage(
    emoji: String,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    /** Katta ko'rinish uchun 512px (files/emoji_hd, faqat hayvonlar): avval 128px, HD tayyor bo'lgach crossfade. Preload qilinmaydi. */
    hd: Boolean = false,
) {
    val key = remember(emoji) { EmojiCache.keyOf(emoji) }
    // Diqqat: produceState kalit o'zgarganda eski value'ni saqlab qoladi (emoji yangilanmay qolardi),
    // shuning uchun holat remember(key) bilan qayta quriladi.
    val resultState = remember(key) { mutableStateOf(EmojiCache.peek(key)) }
    LaunchedEffect(key) {
        if (resultState.value is EmojiResult.Loading) resultState.value = EmojiCache.load(key)
    }
    val result = resultState.value
    val a11y = if (contentDescription.isNullOrEmpty()) {
        Modifier.clearAndSetSemantics { }
    } else {
        Modifier.semantics { this.contentDescription = contentDescription }
    }
    when (val r = result) {
        is EmojiResult.Ready -> {
            val hdState = remember(
                key,
                hd
            ) { mutableStateOf(if (hd) EmojiCache.peekHd(key) else EmojiResult.Missing) }
            LaunchedEffect(key, hd) {
                if (hd && hdState.value is EmojiResult.Loading) hdState.value =
                    EmojiCache.loadHd(key)
            }
            val hdResult = hdState.value
            val hdAlpha by animateFloatAsState(
                if (hdResult is EmojiResult.Ready) 1f else 0f,
                tween(220),
                label = "emojiHd"
            )
            Box(modifier.size(size).then(a11y)) {
                Image(
                    bitmap = r.bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.fillMaxSize(),
                )
                (hdResult as? EmojiResult.Ready)?.let { h ->
                    Image(
                        bitmap = h.bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.Medium,
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = hdAlpha },
                    )
                }
            }
        }

        EmojiResult.Missing -> {
            val fontSize: TextUnit = with(LocalDensity.current) { (size * 0.8f).toSp() }
            Box(modifier.size(size).then(a11y), contentAlignment = Alignment.Center) {
                Text(emoji, style = TextStyle(fontSize = fontSize), textAlign = TextAlign.Center)
            }
        }

        EmojiResult.Loading -> Box(modifier.size(size).then(a11y)) // yuklanmoqda: bo'sh joy
    }
}

@Immutable
sealed interface EmojiResult {
    data object Loading : EmojiResult
    data object Missing : EmojiResult
    class Ready(val bitmap: ImageBitmap) : EmojiResult
}

/**
 * Dekodlangan emoji'lar keshi (asosiy oqimdan foydalaniladi). 128px PNG ~64 KB; to'plam ~110 ta, ya'ni
 * ~7 MB'dan oshmaydi, shuning uchun oddiy map yetarli. [preload] ro'yxatni oldindan isitadi (katta grid sakramasligi uchun).
 */
object EmojiCache {
    private val results = HashMap<String, EmojiResult>()

    /** "🐻‍❄️" -> "1f43b_200d_2744" (FE0F tashlanadi). */
    fun keyOf(emoji: String): String {
        val cps = ArrayList<String>()
        var i = 0
        while (i < emoji.length) {
            val cp = emoji.codePointAtCompat(i)
            i += if (cp > 0xFFFF) 2 else 1
            if (cp != 0xFE0F) cps += cp.toString(16)
        }
        return cps.joinToString("_")
    }

    fun peek(key: String): EmojiResult = results[key] ?: EmojiResult.Loading

    suspend fun load(key: String): EmojiResult {
        results[key]?.let { return it }
        val decoded = withContext(Dispatchers.Default) {
            runCatching { Res.readBytes("files/emoji/$key.png").decodeToImageBitmap() }.getOrNull()
        }
        val r = if (decoded != null) EmojiResult.Ready(decoded) else EmojiResult.Missing
        results[key] = r
        return r
    }

    // HD (512px ~1 MB bitmap) keshi: faqat oxirgi 3 ta (LRU), preload qilinmaydi.
    private const val HD_LIMIT = 3
    private val hdResults = LinkedHashMap<String, EmojiResult>()

    fun peekHd(key: String): EmojiResult {
        val r = hdResults.remove(key) ?: return EmojiResult.Loading
        hdResults[key] = r // LRU: oxiriga
        return r
    }

    suspend fun loadHd(key: String): EmojiResult {
        val cached = peekHd(key)
        if (cached !is EmojiResult.Loading) return cached
        val decoded = withContext(Dispatchers.Default) {
            runCatching {
                Res.readBytes("files/emoji_hd/$key.png").decodeToImageBitmap()
            }.getOrNull()
        }
        val r = if (decoded != null) EmojiResult.Ready(decoded) else EmojiResult.Missing
        hdResults[key] = r
        while (hdResults.size > HD_LIMIT) hdResults.remove(hdResults.keys.first())
        return r
    }

    suspend fun preload(emojis: Collection<String>) {
        emojis.forEach { load(keyOf(it)) }
    }
}

private fun String.codePointAtCompat(index: Int): Int {
    val hi = this[index]
    if (hi.isHighSurrogate() && index + 1 < length) {
        val lo = this[index + 1]
        if (lo.isLowSurrogate()) return 0x10000 + ((hi.code - 0xD800) shl 10) + (lo.code - 0xDC00)
    }
    return hi.code
}
