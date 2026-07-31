package ir.vidzy.app.util.deeplink

import android.app.Application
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

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenHome, destination)
    }

    @Test
    fun parse_filmListRoute_returnsOpenFilmList() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/films"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenFilmList, destination)
    }

    @Test
    fun parse_serialListRoute_returnsOpenSerialList() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/serials"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenSerialList, destination)
    }

    @Test
    fun parse_filmRoute_returnsOpenFilm() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/films/123"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenFilm(123), destination)
    }

    @Test
    fun parse_subscriptionRoute_returnsOpenSubscription() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/users/subscription/9"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenSubscription(9), destination)
    }

    @Test
    fun parse_challengeDetailRoute_returnsOpenChallenge() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/challenges/77"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenChallenge(77), destination)
    }

    @Test
    fun parse_challengeListRoute_returnsOpenChallengeList() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/challenges"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenChallengeList, destination)
    }

    @Test
    fun parse_tagDataRoute_returnsOpenTagData() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/tag-data/cartoon"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenTagData(listOf("cartoon")), destination)
    }

    @Test
    fun parse_nonMatchingRoute_returnsOpenBrowser() {
        val link = "https://example.com/landing"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun parse_malformedFilmId_returnsFinishCurrentActivity() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/films/not-a-number"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.FinishCurrentActivity, destination)
    }

    @Test
    fun parse_uppercaseFilmRoute_stillWorks() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/FiLmS/321"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenFilm(321), destination)
    }

    @Test
    fun parse_htmlEncodedSeparator_normalizesBeforeRouting() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&amp;redirectUrl=/films/123"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenFilm(123), destination)
    }

    @Test
    fun parse_nonMatchingRoute_passesNormalizedLinkToOpenBrowser() {
        val destination = parseDeepLinkDestination("https://example.com?a=1&amp;b=2")

        assertEquals(
            DeepLinkDestination.OpenBrowser("https://example.com?a=1&b=2"),
            destination,
        )
    }

    @Test
    fun parse_supportedRouteWithoutId_returnsNoOp() {
        val destination = parseDeepLinkDestination("vidzy://web.vidzy.ir?films")

        assertEquals(DeepLinkDestination.NoOp, destination)
    }

    @Test
    fun parse_kidzyRoot_returnsOpenBrowser() {
        val link = "https://kidzy.land"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun parse_kidzyWebRouteContainingSupportedAction_returnsOpenBrowser() {
        val link = "https://kidzy.land/films/123"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun parse_kidzyDeepLinkWithTrailingSlash_returnsOpenBrowser() {
        val link = "https://kidzy.land/deeplink/?schema=vidzy&redirectUrl=/home"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.OpenBrowser(link), destination)
    }

    @Test
    fun parse_kidzyDeepLinkWithUnsupportedRoute_returnsNoOp() {
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/unsupported"

        val destination = parseDeepLinkDestination(link)

        assertEquals(DeepLinkDestination.NoOp, destination)
    }

    @Test
    fun parse_vidzyAppLinkWithoutRoute_returnsNoOp() {
        val destination = parseDeepLinkDestination("vidzy://web.vidzy.ir")

        assertEquals(DeepLinkDestination.NoOp, destination)
    }
}
