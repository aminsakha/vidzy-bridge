package ir.kidzyland.story.util.deeplink

import android.app.Activity
import android.content.Intent
import ir.kidzyland.story.model.CategoryUiModel
import ir.kidzyland.story.view.activity.FavouritesActivity
import ir.kidzyland.story.view.activity.HomeActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ActivityDeepLinkExtensionRobolectricTest {
    @Test
    fun `internal home route starts home without browser fallback or deep link data`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var openedLink: String? = null
        val link = "parandeh://web.parandehapp.ir/home"

        activity.handleDeepLink(
            link = link,
            onOpenBrowser = { openedLink = it },
        )

        val nextIntent: Intent = shadowOf(activity).nextStartedActivity
        assertEquals(HomeActivity::class.java.name, nextIntent.component?.className)
        assertNull(nextIntent.data)
        assertNull(openedLink)
    }

    @Test
    fun `marketing home route starts home without browser fallback or deep link data`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var openedLink: String? = null
        val link = "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/home"

        activity.handleDeepLink(
            link = link,
            onOpenBrowser = { openedLink = it },
        )

        val nextIntent: Intent = shadowOf(activity).nextStartedActivity
        assertEquals(HomeActivity::class.java.name, nextIntent.component?.className)
        assertNull(nextIntent.data)
        assertNull(openedLink)
    }

    @Test
    fun `opens external links through browser callback`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var openedLink: String? = null

        activity.handleDeepLink(
            link = "https://example.com",
            onOpenBrowser = { openedLink = it },
        )

        assertEquals("https://example.com", openedLink)
    }

    @Test
    fun `runs profile callback`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var profileOpened = false
        val link = "parandeh://web.parandehapp.ir/profile"

        activity.handleDeepLink(
            link = link,
            onEditProfile = { profileOpened = true },
        )

        assertTrue(profileOpened)
    }

    @Test
    fun `runs category callback`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var category: CategoryUiModel? = null
        val link = "parandeh://web.parandehapp.ir/category/123?title=Animals&imageHash=abc"

        activity.handleDeepLink(
            link = link,
            onOpenCategory = { category = it },
        )

        assertEquals(123L, category?.id)
        assertEquals("Animals", category?.name)
        assertEquals("abc", category?.image)
    }

    @Test
    fun `malformed route does not execute fallback browser`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var openedLink: String? = null
        val link = "parandeh://web.parandehapp.ir/details?productId=bad-id"

        activity.handleDeepLink(
            link = link,
            onOpenBrowser = { openedLink = it },
        )

        assertNull(openedLink)
        assertNull(shadowOf(activity).nextStartedActivity)
    }

    @Test
    fun `unsupported parandeh route does not reopen app or browser`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var openedLink: String? = null
        val link = "parandeh://web.parandehapp.ir/profileUser"

        activity.handleDeepLink(
            link = link,
            onOpenBrowser = { openedLink = it },
        )

        assertNull(openedLink)
        assertNull(shadowOf(activity).nextStartedActivity)
    }

    @Test
    fun `opens favourites activity`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val link = "parandeh://web.parandehapp.ir/faves"

        activity.handleDeepLink(link = link)

        val nextIntent: Intent = shadowOf(activity).nextStartedActivity
        assertEquals(FavouritesActivity::class.java.name, nextIntent.component?.className)
    }

    @Test
    fun `runs challenge callback`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var challengeOpened = false
        val link = "parandeh://web.parandehapp.ir/challenges"

        activity.handleDeepLink(
            link = link,
            onShowChallengeList = { challengeOpened = true },
        )

        assertTrue(challengeOpened)
        assertNull(shadowOf(activity).nextStartedActivity)
    }
}
