package uz.kidsbase.animalsound.core.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class EmojiCacheTest {
    @Test
    fun keyDropsVariationSelector() {
        assertEquals("1f43f", EmojiCache.keyOf("🐿️"))
        assertEquals("1f43f", EmojiCache.keyOf("🐿"))
    }

    @Test
    fun keyJoinsZwjSequence() {
        assertEquals("1f43b_200d_2744", EmojiCache.keyOf("🐻‍❄️"))
    }

    @Test
    fun differentEmojiHaveDifferentKeys() {
        assertNotEquals(EmojiCache.keyOf("🦁"), EmojiCache.keyOf("🐘"))
    }

    @Test
    fun unknownKeyIsLoadingUntilLoaded() {
        assertTrue(EmojiCache.peek("zz_not_loaded") is EmojiResult.Loading)
    }
}
