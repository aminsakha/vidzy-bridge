package ir.vidzy.app.util.deeplink

import android.app.Activity
import android.app.Application
import android.content.Intent
import ir.vidzy.app.feature.movies.SingleMoviesActivity
import ir.vidzy.app.feature.serial.SerialActivity
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.feature.videoslist.VideoListActivity
import ir.vidzy.app.view.activity.*
import ir.vidzy.app.viewmodel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, manifest = Config.NONE)
class ActivityDeepLinkExtensionRobolectricTest {

    @Test
    fun handleDeepLink_openFilmList_startsFilmsActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()

        activity.handleDeepLink("vidzy://web.vidzy.ir/films")

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(FilmsActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openSerialList_startsCollectionActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()

        activity.handleDeepLink("vidzy://web.vidzy.ir/serials")

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(CollectionActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openHome_startsMainActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "vidzy://web.vidzy.ir/home"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(MainActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openBrowser_startsBrowserIntent() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://example.com/path"

        activity.handleDeepLink(link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(Intent.ACTION_VIEW, startedIntent.action)
        assertEquals(link, startedIntent.dataString)
    }

    @Test
    fun handleDeepLink_malformedFilmId_finishesActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/films/not-a-number"

        activity.handleDeepLink(link = link)

        assertTrue(activity.isFinishing)
    }

    @Test
    fun handleDeepLink_openBrowser_withInternalHttpsFilm_startsFilmActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/films/123"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(SingleMoviesActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openBrowser_withInternalAppFilm_startsFilmActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "vidzy://web.vidzy.ir/films/123"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(SingleMoviesActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openSubscription_withHttpsLink_startsSubscriptionActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/users/subscription/42"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(SubscriptionActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openSerial_withHttpsLink_startsSerialActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/seasons/55"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(SerialActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openSeason_withHttpsLink_startsGridVideoListActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/episodes/77"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(VideoListActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openTagData_withHttpsLink_startsGridVideoListActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/tag-data/action"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(VideoListActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_openChallengeDetail_withHttpsLink_startsChallengeActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/challenges/999"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(ChallengeActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_uppercaseFilmRoute_startsFilmActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/FILMS/123"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(SingleMoviesActivity::class.java.name, startedIntent.component?.className)
    }

    @Test
    fun handleDeepLink_malformedSeasonId_finishesActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/episodes/not-a-number"

        activity.handleDeepLink(link = link)

        assertTrue(activity.isFinishing)
    }

    @Test
    fun handleDeepLink_malformedSerialId_finishesActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/seasons/not-a-number"

        activity.handleDeepLink(link = link)

        assertTrue(activity.isFinishing)
    }

    @Test
    fun handleDeepLink_emptyTag_finishesActivity() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/tag-data/"

        activity.handleDeepLink(link = link)

        assertTrue(activity.isFinishing)
    }

    @Test
    fun handleDeepLink_malformedChallengeId_startsMainActivityChallengePage() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/challenges/not-a-number"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertEquals(MainActivity::class.java.name, startedIntent.component?.className)
        assertEquals(
            MainViewModel.MainPageState.CHALLENGE,
            startedIntent.getSerializableExtra(MainActivity.PAGE_STATE_KEY),
        )
    }

    @Test
    fun handleDeepLink_supportedRouteWithoutId_doesNothing() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "vidzy://web.vidzy.ir?films"

        activity.handleDeepLink(link = link)

        assertNull(shadowOf(activity).nextStartedActivity)
        assertTrue(!activity.isFinishing)
    }

    @Test
    fun handleDeepLink_vidzyAppLinkWithoutRoute_doesNothing() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()

        activity.handleDeepLink("vidzy://web.vidzy.ir")

        assertNull(shadowOf(activity).nextStartedActivity)
        assertTrue(!activity.isFinishing)
    }

    @Test
    fun handleDeepLink_openChallengeList_startsMainActivityChallengePage() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "https://kidzy.land/deeplink?schema=vidzy&redirectUrl=/challenges"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertEquals(MainActivity::class.java.name, startedIntent.component?.className)
        assertEquals(
            MainViewModel.MainPageState.CHALLENGE,
            startedIntent.getSerializableExtra(MainActivity.PAGE_STATE_KEY),
        )
    }

    @Test
    fun handleDeepLink_buySubscription_startsMainActivityWithPaymentUri() {
        val activity = Robolectric.buildActivity(TestActivity::class.java).setup().get()
        val link = "vidzy://web.vidzy.ir/subscription/payment"

        activity.handleDeepLink(link = link)

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertEquals(MainActivity::class.java.name, startedIntent.component?.className)
        assertEquals(link, startedIntent.getStringExtra("payment_uri_key"))
    }

    class TestActivity : Activity()
}
