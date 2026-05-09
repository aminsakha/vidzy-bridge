package ir.kidzyland.story.util.deeplink

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DeepLinkParserTest {
    @Test
    fun `parses valid internal story route`() {
        val link = "parandeh://web.parandehapp.ir/stories?productId=42"

        val destination = DeepLinkParser.parse(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.PlayStory(42), destination)
    }

    @Test
    fun `parses details path id route`() {
        val link = "parandeh://web.parandehapp.ir/details/24"

        val destination = DeepLinkParser.parse(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.StoryDetails(24), destination)
    }

    @Test
    fun `parses marketing redirect route`() {
        val link =
            "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/details?productId=7"

        val destination = DeepLinkParser.parse(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.StoryDetails(7), destination)
    }

    @Test
    fun `falls back to browser for external link`() {
        val link = "https://example.com/profile"

        val destination = DeepLinkParser.parse(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun `handles malformed story id safely`() {
        val link = "parandeh://web.parandehapp.ir/stories?productId=bad-id"

        val destination = DeepLinkParser.parse(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.MalformedInternalLink(link), destination)
    }

    @Test
    fun `matches routes case insensitively`() {
        val link = "parandeh://web.parandehapp.ir/CHALLENGES"

        val destination = DeepLinkParser.parse(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.Challenges, destination)
    }

    @Test
    fun `parses category route details`() {
        val link = "parandeh://web.parandehapp.ir/category/123?title=Animals&imageHash=abc"

        val destination = DeepLinkParser.parse(link, Uri.parse(link))

        assertTrue(destination is DeepLinkDestination.OpenCategory)
        destination as DeepLinkDestination.OpenCategory
        assertEquals(123, destination.categoryId)
        assertEquals("Animals", destination.title)
        assertEquals("abc", destination.imageHash)
    }
}
