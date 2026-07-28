package ir.vidzy.app.util.deeplink

import android.app.Application
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, manifest = Config.NONE)
class DeepLinkParserTest {

    @Test
    fun parse_homeRoute_returnsOpenHome() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/home"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenHome, destination)
    }

    @Test
    fun parse_filmRoute_returnsOpenFilm() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/films/123"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenFilm(123), destination)
    }

    @Test
    fun parse_subscriptionRoute_returnsOpenSubscription() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/users/subscription/9"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenSubscription(9), destination)
    }

    @Test
    fun parse_challengeDetailRoute_returnsOpenChallenge() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/challenges/77"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenChallenge(77), destination)
    }

    @Test
    fun parse_challengeListRoute_returnsOpenChallengeList() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/challenges"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenChallengeList, destination)
    }

    @Test
    fun parse_tagDataRoute_returnsOpenTagData() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/tag-data/cartoon"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenTagData(listOf("cartoon")), destination)
    }

    @Test
    fun parse_nonMatchingRoute_returnsOpenBrowser() {
        val link = "https://example.com/landing"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun parse_malformedFilmId_returnsFinishCurrentActivity() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/films/not-a-number"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.FinishCurrentActivity, destination)
    }

    @Test
    fun parse_uppercaseFilmRoute_stillWorks() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/FiLmS/321"

        val destination = parseDeepLinkDestination(link, Uri.parse(link))

        assertEquals(DeepLinkDestination.OpenFilm(321), destination)
    }
}
