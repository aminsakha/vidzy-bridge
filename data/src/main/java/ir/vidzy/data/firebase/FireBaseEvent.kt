package ir.vidzy.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ir.vidzy.data.BuildConfig
import javax.inject.Inject

class FirebaseEvent @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) {
    companion object {
        private const val OPEN_APP_LOGIN_MODE_EVENT = "open_app_login_mode_event"
        private const val LOGIN_DEPENDENT_USER_EVENT = "login_dependent_user_event"
        private const val SIGNUP_DEPENDENT_USER_EVENT = "signup_dependent_user_event"
        private const val PLAY_VIDEO_EVENT = "PlayVideo"
        private const val NOT_LOADING_VIDEO_EVENT = "not_loading_video_event"
        private const val OPEN_COLLECTION_EVENT = "open_collection_event"
        private const val NOT_LOADING_COLLECTION_SEASONS_EVENT =
            "not_loading_collection_seasons_event"
        private const val OPEN_SEASON_EVENT = "open_season_event"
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
        private const val CLICK_ON_ABOUT_US =
            "ClickOnAboutUsButton"
        private const val CLICK_ON_PRIVACY =
            "ClickOnPrivacyPolicyButton"

    }



    fun loginAsDependentUser() {
        sentEvent(LOGIN_DEPENDENT_USER_EVENT)
    }

    fun signupAsDependentUser() {
        sentEvent(SIGNUP_DEPENDENT_USER_EVENT)
    }

    fun clickOnAboutUs() {
        sentEvent(CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        sentEvent(CLICK_ON_PRIVACY)
    }


    fun playVideoEvent(title: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(PLAY_VIDEO_EVENT, bundle)
    }

    fun notLoadingVideoEvent(title: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(NOT_LOADING_VIDEO_EVENT, bundle)
    }

    fun openCollectionEvent(title: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(OPEN_COLLECTION_EVENT, bundle)
    }

    fun notLoadingCollectionSeasonsEvent(title: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(NOT_LOADING_COLLECTION_SEASONS_EVENT, bundle)
    }

    fun openSeasonEvent(title: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(OPEN_SEASON_EVENT, bundle)
    }

    fun notLoadingSeasonEpisodesEvent(title: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(NOT_LOADING_SEASON_EPISODES_EVENT, bundle)
    }

    fun notLoadingHomePageListsEvent() {
        val bundle = Bundle()
        sentEvent(NOT_LOADING_HOME_PAGE_LISTS_EVENT, bundle)
    }

    fun openSubscriptionFromProfilePage() {
        sentEvent(OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE_EVENT)
    }

    fun openSubscriptionFromSinglePage() {
        sentEvent(OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE_EVENT)
    }

    fun openSubscriptionFromProfilePageBuy() {
        sentEvent(OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE_BUY_EVENT)
    }

    fun openSubscriptionFromSinglePageBuy() {
        sentEvent(OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE_BUY_EVENT)
    }


    fun openAppLoginMode(id: Long) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, id.toString())
        sentEvent(OPEN_APP_LOGIN_MODE_EVENT, bundle)
    }


    private fun sentEvent(key: String, bundle: Bundle? = null) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

}