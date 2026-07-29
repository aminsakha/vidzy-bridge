package ir.kidzyland.story.util.deeplink

import org.junit.Assert.assertEquals
import org.junit.Test

class DeepLinkNormalizerTest {
    @Test
    fun `converts html escaped ampersands`() {
        val link = "https://example.com?a=1&amp;b=2"

        assertEquals("https://example.com?a=1&b=2", DeepLinkNormalizer.normalize(link))
    }

    @Test
    fun `preserves raw ampersands and percent encoding`() {
        val link = "https://example.com?next=https%3A%2F%2Fnested.example%2F%3Fa%3D1%26b%3D2&x=3"

        assertEquals(link, DeepLinkNormalizer.normalize(link))
    }

    @Test
    fun `does not repeatedly decode escaped text`() {
        val link = "https://example.com?a=1&amp;amp;b=2"

        assertEquals(
            "https://example.com?a=1&amp;b=2",
            DeepLinkNormalizer.normalize(link),
        )
    }
}
