package ir.vidzy.data.firebase

import com.google.firebase.analytics.FirebaseAnalytics
import ir.metrix.Metrix
import ir.vidzy.data.BuildConfig

class MetricsEvent {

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
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(PLAY_VIDEO_EVENT, hashMap)
    }

    fun notLoadingVideoEvent(title: String) {
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(NOT_LOADING_VIDEO_EVENT, hashMap)
    }

    fun openCollectionEvent(title: String) {
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(OPEN_COLLECTION_EVENT, hashMap)
    }

    fun notLoadingCollectionSeasonsEvent(title: String) {
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(NOT_LOADING_COLLECTION_SEASONS_EVENT, hashMap)
    }

    fun openSeasonEvent(title: String) {
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(OPEN_SEASON_EVENT, hashMap)
    }

    fun notLoadingSeasonEpisodesEvent(title: String) {
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(NOT_LOADING_SEASON_EPISODES_EVENT, hashMap)
    }

    fun notLoadingHomePageListsEvent() {
        val hashMap = HashMap<String, String>()
        sentEvent(NOT_LOADING_HOME_PAGE_LISTS_EVENT, hashMap)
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
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = id.toString()
        sentEvent(OPEN_APP_LOGIN_MODE_EVENT, hashMap)
    }


    private fun sentEvent(key: String, hashMap: HashMap<String, String>? = null) {
        if (!BuildConfig.DEBUG) {
            Metrix.newEvent(key, hashMap)
        }
    }


}