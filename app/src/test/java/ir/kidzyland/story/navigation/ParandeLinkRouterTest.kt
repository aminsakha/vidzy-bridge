package ir.kidzyland.story.navigation

import android.app.Application
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [35], application = Application::class)
class ParandeLinkRouterTest {
    @Test
    fun routesAllAgreedDestinationsFromBothLinkFormats() {
        val routes = mapOf(
            "/home" to HomeRoute,
            "/stories?productId=123" to PlayerRoute(123),
            "/categories" to AllCategoriesRoute,
            "/category/7" to CategoryStoriesRoute(7),
            "/characters/8" to CharacterStoriesRoute(8),
            "/profile" to ProfileRoute,
            "/faves" to FavoritesRoute,
            "/downloads" to DownloadsRoute,
            "/search" to SearchRoute,
            "/challenges" to ChallengeListRoute,
            "/challenges/9" to ChallengeDetailRoute(9),
            "/interactive-stories" to InteractiveStoriesRoute,
        )
        routes.forEach { (path, route) ->
            val expected = ParandeLinkRouter.Target.Destination(route)
            assertEquals(path, expected, ParandeLinkRouter.resolve(APP_BASE + path))
            assertEquals(path, expected, ParandeLinkRouter.resolve(CAMPAIGN_BASE + path))
        }
    }

    @Test
    fun acceptsCampaignArgumentsAndIgnoresUnusedCategoryMetadata() {
        assertEquals(
            ParandeLinkRouter.resolve(
                "${CAMPAIGN_BASE}/stories&amp;productId=123&pwaRedirectUrl=/player/123&forceOpenApp=true",
            ),
            ParandeLinkRouter.Target.Destination(PlayerRoute(123)),
        )
        assertEquals(
            ParandeLinkRouter.resolve(
                "${CAMPAIGN_BASE}%2Fcategory%2F7%3Ftitle%3DNight%2520Stories&imageHash=abc",
            ),
            ParandeLinkRouter.Target.Destination(CategoryStoriesRoute(7)),
        )
    }

    @Test
    fun opensOrdinaryWebLinksAndRejectsInvalidParandeLinks() {
        val external = "https://example.com/challenges"
        assertEquals(
            ParandeLinkRouter.resolve(external),
            ParandeLinkRouter.Target.Browser(external)
        )
        listOf(
            "$APP_BASE/details?productId=123",
            "$APP_BASE/stories",
            "$APP_BASE/stories?productId=no",
            "$APP_BASE/stories?productId=0",
            "$APP_BASE/stories?productId=1&productId=2",
            "$APP_BASE/category/-1",
            "$APP_BASE/challenges/9223372036854775808",
            "$APP_BASE/interactive-stories/10",
            "$CAMPAIGN_BASE/interactive-stories/10",
            "$CAMPAIGN_BASE//example.com/home",
            "${CAMPAIGN_BASE}https://example.com/home",
            "parandeh://other.example/home",
            "javascript:alert(1)",
        ).forEach { link ->
            assertNull(link, ParandeLinkRouter.resolve(link))
        }
        assertEquals(
            ParandeLinkRouter.resolve("$APP_BASE/interactive-stories?url=https://example.com"),
            ParandeLinkRouter.Target.Destination(InteractiveStoriesRoute),
        )
    }

    @Test
    fun rejectsMalformedEncodingInDeepLinks() {
        listOf(
            "$APP_BASE/category/%ZZ",
            "$APP_BASE/stories?productId=%",
            "${CAMPAIGN_BASE}%2Fstories%3FproductId%3D%25ZZ",
            "${CAMPAIGN_BASE}%2Fprofile%3Ftitle%3D%FF",
        ).forEach { link ->
            assertNull(link, ParandeLinkRouter.resolve(link))
        }
    }

    private companion object {
        const val APP_BASE = "parandeh://web.parandehapp.ir"
        const val CAMPAIGN_BASE = "https://kidzy.land/deeplink?schema=parandeh&redirectUrl="
    }
}
