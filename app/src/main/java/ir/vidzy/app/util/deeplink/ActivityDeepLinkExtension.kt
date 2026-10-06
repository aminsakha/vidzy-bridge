package ir.vidzy.app.util.deeplink

import android.app.Activity
import android.util.Log
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.movies.SingleMoviesActivity
import ir.vidzy.app.feature.serial.SerialActivity
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.feature.videoslist.VideoListActivity
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.view.activity.*

/** deep link */
fun Activity.handleDeepLink(link: String, source: SourceScreens = SourceScreens.DEEPLINK) {
    when (val destination = parseDeepLinkDestination(link).also {  Log.d("deeep","$it") }) {
        DeepLinkDestination.OpenHome -> {
            MainActivity.showHomePage(this)
        }

        is DeepLinkDestination.OpenSubscription -> {
            SubscriptionActivity.showSubscription(
                this,
                redirectUrl = BuildConfig.PAYMENT_REDIRECT_URL,
                selectedSubscriptionId = destination.subscriptionId,
            )
        }

        is DeepLinkDestination.BuySubscription -> {
            MainActivity.showPaymentResult(this, destination.uri)
        }

        DeepLinkDestination.OpenFilmList -> {
            FilmsActivity.showMoviesActivity(this)
        }

        DeepLinkDestination.OpenSerialList -> {
            CollectionActivity.showCollectionActivity(this)
        }

        is DeepLinkDestination.OpenFilm -> {
            SingleMoviesActivity.showVideo(this, destination.videoId, SourceScreens.DEEPLINK)
        }

        is DeepLinkDestination.OpenSeason -> {
            VideoListActivity.showSeasonActivity(this, seasonId = destination.seasonId)
        }

        is DeepLinkDestination.OpenSerial -> {
            SerialActivity.showSerial(this, serialId = destination.serialId, SourceScreens.DEEPLINK)
        }

        DeepLinkDestination.OpenProfile -> {
            MainActivity.showProfilePage(this)
        }

        is DeepLinkDestination.OpenTagData -> {
            VideoListActivity.showTagDataActivity(this, destination.tags)
        }

        is DeepLinkDestination.OpenChallenge -> {
            ChallengeActivity.showChallengeDetail(this, entityId = destination.entityId, source = source)
        }

        DeepLinkDestination.OpenChallengeList -> {
            MainActivity.showChallengePage(this)
        }

        is DeepLinkDestination.OpenBrowser -> {
            openUrlInBrowser(destination.url)
        }

        DeepLinkDestination.FinishCurrentActivity -> {
            finish()
        }

        DeepLinkDestination.NoOp -> Unit
    }
}
