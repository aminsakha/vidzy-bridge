package ir.kidzyland.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import javax.inject.Inject

/**
 * Send event to Firebase and Metrix
 */
class EventManager @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) {
    companion object {
        private const val ANALYTICS_EVENTS = "Events"

        //private const val FIREBASE_OPEN_APP_LOGIN_MODE = "click_on_login_button"
        private const val FIREBASE_PLAY_STORY = "play_story"
        private const val FIREBASE_OPEN_STORY_FROM_HOME_PAGE = "open_story_from_home_page"
        private const val FIREBASE_OPEN_STORY_FROM_LIST_PAGE = "open_story_from_list_page"
        private const val FIREBASE_PLAY_STORY_ERROR = "play_story_error"
        private const val FIREBASE_PLAY_STORY_SCREEN_TIME = "play_story_screen_time"
        private const val FIREBASE_OPEN_LIST_PAGE = "open_list_page"
        private const val FIREBASE_OPEN_LIST_PAGE_ERROR = "open_list_page_error"
        private const val FIREBASE_OPEN_HOME_PAGE_ERROR = "open_home_page_error"
        private const val FIREBASE_OPEN_HOME_PAGE_SCREEN_TIME = "open_home_page_screen_time"
        private const val FIREBASE_LOGIN_DEPENDENT_USER = "login_dependent_user"
        private const val FIREBASE_SIGNUP_DEPENDENT_USER = "signup_dependent_user"
        private const val FIREBASE_CLICK_ON_SHARE = "click_on_share_button"
        private const val FIREBASE_CLICK_ON_ABOUT_US = "click_on_about_us_button"
        private const val FIREBASE_CLICK_ON_PRIVACY = "click_on_privacy_policy_button"
        private const val FIREBASE_SEND_MOBILE_NUMBER = "send_mobile_number"
        private const val FIREBASE_SELECT_USER_FROM_LIST = "select_user_from_list"
        private const val FIREBASE_SEND_USER_INFO = "send_user_info"
        private const val FIREBASE_SEND_OTP_CODE = "send_OTP_code"
        private const val FIREBASE_GET_TOKEN = "get_token"

    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
    }

    fun signupAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :registerAsDependentUser()")
        sendFirebaseEvent(FIREBASE_SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnAboutUs()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnAboutUsOnPrivacy()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PRIVACY)
    }

    fun playStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY, bundle)
    }

    fun openStoryFromHomePageEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openStoryFromHomePageEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_FROM_HOME_PAGE, bundle)
    }

    fun openStoryFromListPageEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openStoryFromListPageEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_FROM_LIST_PAGE, bundle)
    }

    fun playStoryErrorEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playStoryErrorEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY_ERROR, bundle)
    }

    fun playStoryScreenTimeEvent(entityId: Long, title: String, screenTimeInMillis: Long) {
        Logger.d(ANALYTICS_EVENTS, " :playStoryScreenTimeEvent(), title :$title, screenTime = $screenTimeInMillis")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.EXTEND_SESSION, screenTimeInMillis)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY_SCREEN_TIME, bundle)
    }

    fun openListPageEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openListPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE)

    }

    fun openListPageErrorEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openListPageErrorEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE_ERROR)

    }

    fun openHomePageErrorEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openHomePageErrorEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_HOME_PAGE_ERROR)

    }

    fun openHomePageScreenTimeEvent(screenTimeInMillis: Long) {
        Logger.d(ANALYTICS_EVENTS, " :openHomePageScreenTimeEvent(), screenTime = $screenTimeInMillis")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.EXTEND_SESSION, screenTimeInMillis)
        }
        sendFirebaseEvent(FIREBASE_OPEN_HOME_PAGE_SCREEN_TIME, bundle)

    }


    fun clickOnShare(title: String, entityId: Long) {
        Logger.d(ANALYTICS_EVENTS, " :clickOnShare(), title : $title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SHARE, bundle)
    }

    fun sendMobileNumber() {
        Logger.d(ANALYTICS_EVENTS, " :sendMobileNumber()")
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
    }

    fun selectUserFromList() {
        Logger.d(ANALYTICS_EVENTS, " :selectUserFromList()")
        sendFirebaseEvent(FIREBASE_SELECT_USER_FROM_LIST)
    }

    fun sendUserInfo() {
        Logger.d(ANALYTICS_EVENTS, " :sendUserInfo()")
        sendFirebaseEvent(FIREBASE_SEND_USER_INFO)
    }

    fun sendOtpCode() {
        Logger.d(ANALYTICS_EVENTS, " :sendOtpCode()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE)
    }

    fun getToken() {
        Logger.d(ANALYTICS_EVENTS, " :getToken()")
        sendFirebaseEvent(FIREBASE_GET_TOKEN)
    }


    private fun sendFirebaseEvent(key: String, bundle: Bundle? = null) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

}