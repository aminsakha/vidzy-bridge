package ir.kidzyland.story.util.deeplink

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
    fun `parses internal home route`() {
        val link = "parandeh://web.parandehapp.ir/home"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.OpenHome, destination)
    }

    @Test
    fun `parses html escaped marketing home route`() {
        val link = "https://kidzy.land/deeplink?schema=parandeh&amp;redirectUrl=/home"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.OpenHome, destination)
    }

    @Test
    fun `parses valid internal story route`() {
        val exitRedirectUrl = "https://www.google.com"
        val link =
            "https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&" +
                "redirectUrl=%2Fstories%3FproductId%3D47589612%26" +
                "exitRedirectUrl%3Dhttps%253A%252F%252Fwww.google.com"
        val linkWithoutExitRedirect = "parandeh://web.parandehapp.ir/stories?productId=42"

        val destination = DeepLinkParser.parse(link)
        val destinationWithoutExitRedirect = DeepLinkParser.parse(linkWithoutExitRedirect)

        assertEquals(DeepLinkDestination.PlayStory(47589612, exitRedirectUrl), destination)
        assertEquals(DeepLinkDestination.PlayStory(42), destinationWithoutExitRedirect)
    }

    @Test
    fun `parses top level exit redirect`() {
        val exitRedirectUrl = "https://example.com/exit?source=parandeh"
        val link =
            "https://kidzy.land/deeplink?schema=parandeh&" +
                "redirectUrl=/stories?productId=42&" +
                "exitRedirectUrl=https%3A%2F%2Fexample.com%2Fexit%3Fsource%3Dparandeh"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.PlayStory(42, exitRedirectUrl), destination)
    }

    @Test
    fun `parses details path id route`() {
        val link = "parandeh://web.parandehapp.ir/details/24"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.StoryDetails(24), destination)
    }

    @Test
    fun `parses marketing redirect route`() {
        val link = "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/details?productId=7"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.StoryDetails(7), destination)
    }

    @Test
    fun `opens kidzy root as a web link`() {
        val link = "https://kidzy.land?redirectUrl=/home"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun `requires exact kidzy deep link path`() {
        val link = "https://kidzy.land/deeplink/?redirectUrl=/home"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun `does not classify another host as a kidzy deep link`() {
        val link = "https://example.com/deeplink?redirectUrl=/home"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun `ignores unsupported kidzy deep link route`() {
        val link = "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/unsupported"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.NoOp, destination)
    }

    @Test
    fun `ignores unsupported parandeh route`() {
        val link = "parandeh://web.parandehapp.ir/profileUser"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.NoOp, destination)
    }

    @Test
    fun `falls back to browser for external link`() {
        val link = "https://example.com/profile"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun `handles malformed story id safely`() {
        val link = "parandeh://web.parandehapp.ir/stories?productId=bad-id"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.MalformedInternalLink(link), destination)
    }

    @Test
    fun `matches routes case insensitively`() {
        val link = "parandeh://web.parandehapp.ir/CHALLENGES"

        val destination = DeepLinkParser.parse(link)

        assertEquals(DeepLinkDestination.Challenges, destination)
    }

    @Test
    fun `parses category route details`() {
        val link = "parandeh://web.parandehapp.ir/category/123?title=Animals&imageHash=abc"

        val destination = DeepLinkParser.parse(link)

        assertTrue(destination is DeepLinkDestination.OpenCategory)
        destination as DeepLinkDestination.OpenCategory
        assertEquals(123, destination.categoryId)
        assertEquals("Animals", destination.title)
        assertEquals("abc", destination.imageHash)
    }
}
