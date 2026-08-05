package ir.vidzy.app.util.deeplink

import org.junit.Assert.assertEquals
import org.junit.Test

class DeepLinkNormalizerTest {

    @Test
    fun normalize_decodesOnlyAmpEntityOnce() {
        assertEquals("a&b", DeepLinkNormalizer.normalize("a&amp;b"))
        assertEquals("a&b", DeepLinkNormalizer.normalize("a&b"))
        assertEquals("a%26b", DeepLinkNormalizer.normalize("a%26b"))
        assertEquals("a&amp;b", DeepLinkNormalizer.normalize("a&amp;amp;b"))

        val nestedUrl = "redirectUrl=https%3A%2F%2Fexample.com%2Fwatch%3Fa%3D1%26b%3D2"
        assertEquals(nestedUrl, DeepLinkNormalizer.normalize(nestedUrl))
    }
}
