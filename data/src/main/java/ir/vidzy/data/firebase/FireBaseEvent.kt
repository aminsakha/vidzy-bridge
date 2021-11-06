package ir.vidzy.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ir.vidzy.data.BuildConfig
import javax.inject.Inject

class FirebaseEvent @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) {
    companion object {
        private const val LOGIN_MAIN_USER_EVENT = "login_main_user_event"
        private const val OPEN_APP_EVENT = "open_app_event"
        private const val OPEN_APP_LOGIN_MODE_EVENT = "open_app_login_mode_event"
        private const val LOGIN_DEPENDENT_USER_EVENT = "login_dependent_user_event"
        private const val SIGNUP_DEPENDENT_USER_EVENT = "signup_dependent_user_event"
        private const val PLAY_VIDEO_EVENT = "play_video_event"
        private const val NOT_LOADING_VIDEO_EVENT = "not_loading_video_event"
        private const val OPEN_COLLECTION_EVENT = "open_collection_event"
        private const val NOT_LOADING_COLLECTION_SEASONS_EVENT =
            "not_loading_collection_seasons_event"
        private const val NOT_LOADING_SEASON_EPISODES_EVENT = "not_loading_season_episodes_event"
        private const val NOT_LOADING_HOME_PAGE_LISTS_EVENT = "not_loading_home_page_lists_event"
        private const val OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE_EVENT =
            "open_subscription_from_profile_page_event"
        private const val OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE_EVENT =
            "open_subscription_from_single_page_event"
        private const val OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE_BUY_EVENT =
            "open_subscription_from_profile_page_buy_event"
        private const val OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE_BUY_EVENT =
            "open_subscription_from_single_page_buy_event"

    }

    fun openAppEvent() {
        val bundle = Bundle()
        sentEvent(OPEN_APP_EVENT, bundle)
    }

    fun loginAsMainUser() {
        val bundle = Bundle()
        sentEvent(LOGIN_MAIN_USER_EVENT, bundle)
    }

    fun loginAsDependentUser() {
        val bundle = Bundle()
        sentEvent(LOGIN_DEPENDENT_USER_EVENT, bundle)
    }

    fun signupAsDependentUser() {
        val bundle = Bundle()
        sentEvent(SIGNUP_DEPENDENT_USER_EVENT, bundle)
    }

    fun playVideoEvent(videoId: Int) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, videoId.toString())
        sentEvent(PLAY_VIDEO_EVENT, bundle)
    }

    fun notLoadingVideoEvent(videoId: Int) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, videoId.toString())
        sentEvent(NOT_LOADING_VIDEO_EVENT, bundle)
    }

    fun openCollectionEvent(serialId: Int) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, serialId.toString())
        sentEvent(OPEN_COLLECTION_EVENT, bundle)
    }

    fun notLoadingCollectionSeasonsEvent(serialId: Int) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, serialId.toString())
        sentEvent(NOT_LOADING_COLLECTION_SEASONS_EVENT, bundle)
    }

    fun notLoadingSeasonEpisodesEvent(seasonId: Int) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, seasonId.toString())
        sentEvent(NOT_LOADING_SEASON_EPISODES_EVENT, bundle)
    }

    fun notLoadingHomePageListsEvent() {
        val bundle = Bundle()
        sentEvent(NOT_LOADING_HOME_PAGE_LISTS_EVENT, bundle)
    }

    fun openSubscriptionFromProfilePage() {
        val bundle = Bundle()
        sentEvent(OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE_EVENT, bundle)
    }

    fun openSubscriptionFromSinglePage() {
        val bundle = Bundle()
        sentEvent(OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE_EVENT, bundle)
    }

    fun openSubscriptionFromProfilePageBuy() {
        val bundle = Bundle()
        sentEvent(OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE_BUY_EVENT, bundle)
    }

    fun openSubscriptionFromSinglePageBuy() {
        val bundle = Bundle()
        sentEvent(OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE_BUY_EVENT, bundle)
    }


    fun openAppLoginMode(id: Long) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, id.toString())
        sentEvent(OPEN_APP_LOGIN_MODE_EVENT, bundle)
    }


    private fun sentEvent(key: String, bundle: Bundle) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

}