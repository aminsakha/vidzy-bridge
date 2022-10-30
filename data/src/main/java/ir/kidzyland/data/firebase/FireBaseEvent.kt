package ir.kidzyland.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceEvent
import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import javax.inject.Inject

/**
 * Send event to Firebase and Metrix
 */
class EventManager @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) {
    companion object {
        private const val ANALYTICS_EVENTS = "Events"

        // Firebase
        //private const val FIREBASE_OPEN_APP_LOGIN_MODE = "click_on_login_button"
        private const val FIREBASE_PLAY_STORY = "play_story"
        private const val FIREBASE_OPEN_STORY_FROM_HOME_PAGE = "open_story_from_home_page"
        private const val FIREBASE_OPEN_STORY_FROM_LIST_PAGE = "open_story_from_list_page"
        private const val FIREBASE_PLAY_STORY_ERROR = "play_story_error"
        private const val FIREBASE_PLAY_STORY_SCREEN_TIME = "play_story_screen_time"
        private const val FIREBASE_OPEN_LIST_PAGE = "open_list_page"
        private const val FIREBASE_OPEN_LIST_PAGE_ERROR = "open_list_page_error"
        private const val FIREBASE_OPEN_HOME_PAGE_ERROR = "open_home_page_error"
        private const val FIREBASE_REGISTER_STORY_ERROR = "register_story_error"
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
        private const val FIREBASE_CLICK_ON_SUGGESTED_STORY = "click_on_suggested_story"
        private const val FIREBASE_OPEN_SEARCH_PAGE = "open_search_page"
        private const val FIREBASE_OPEN_STORY_FROM_SEARCH_PAGE = "open_story_from_search_page"


        // Ad trace
        private const val AD_TRACE_PLAY_STORY = "vr5xad"
        private const val AD_TRACE_OPEN_STORY_FROM_HOME_PAGE = "y573mm"
        private const val AD_TRACE_OPEN_STORY_FROM_LIST_PAGE = "sha9t0"
        private const val AD_TRACE_PLAY_STORY_ERROR = "t1cagw"
        private const val AD_TRACE_PLAY_STORY_SCREEN_TIME = "5t2oyf"
        private const val AD_TRACE_REGISTER_STORY_ERROR = "y2qxfi"
        private const val AD_TRACE_OPEN_LIST_PAGE = "66qjgg"
        private const val AD_TRACE_OPEN_LIST_PAGE_ERROR = "p1dovd"
        private const val AD_TRACE_OPEN_HOME_PAGE_ERROR = "htr93s"
        private const val AD_TRACE_OPEN_HOME_PAGE_SCREEN_TIME = "y9pl1z"
        private const val AD_TRACE_LOGIN_DEPENDENT_USER = "ffop7u"
        private const val AD_TRACE_SIGNUP_DEPENDENT_USER = "7lhqol"
        private const val AD_TRACE_CLICK_ON_SHARE = "ic82oj"
        private const val AD_TRACE_CLICK_ON_ABOUT_US = "rwl0gj"
        private const val AD_TRACE_CLICK_ON_PRIVACY = "bedg0i"
        private const val AD_TRACE_SEND_MOBILE_NUMBER = "q8u54h"
        private const val AD_TRACE_SELECT_USER_FROM_LIST = "lo1ytv"
        private const val AD_TRACE_SEND_USER_INFO = "d1k0ev"
        private const val AD_TRACE_SEND_OTP_CODE = "2mcw10"
        private const val AD_TRACE_GET_TOKEN = "y7cy56"
        private const val AD_TRACE_CLICK_ON_SUGGESTED_STORY = "w3ja5a"
        private const val AD_TRACE_OPEN_SEARCH_PAGE = "skh3kz"
        private const val AD_TRACE_OPEN_STORY_FROM_SEARCH_PAGE = "4vi7j2"


    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        sendAdTraceEvent(AD_TRACE_LOGIN_DEPENDENT_USER)
    }

    fun signupAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :registerAsDependentUser()")
        sendFirebaseEvent(FIREBASE_SIGNUP_DEPENDENT_USER)
        sendAdTraceEvent(AD_TRACE_SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnAboutUs()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_ABOUT_US)
        sendAdTraceEvent(AD_TRACE_CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnAboutUsOnPrivacy()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PRIVACY)
        sendAdTraceEvent(AD_TRACE_CLICK_ON_PRIVACY)
    }

    fun playStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_PLAY_STORY, hashMap)
    }

    fun openStoryFromHomePageEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openStoryFromHomePageEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_FROM_HOME_PAGE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_OPEN_STORY_FROM_HOME_PAGE, hashMap)
    }

    fun openStoryFromListPageEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openStoryFromListPageEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_FROM_LIST_PAGE, bundle)


        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_OPEN_STORY_FROM_LIST_PAGE, hashMap)
    }

    fun playStoryErrorEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playStoryErrorEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY_ERROR, bundle)


        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_PLAY_STORY_ERROR, hashMap)
    }

    fun registerStoryErrorEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :registerStoryErrorEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_REGISTER_STORY_ERROR, bundle)


        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_REGISTER_STORY_ERROR, hashMap)
    }

    fun playStoryScreenTimeEvent(entityId: Long, title: String, screenTimeInMillis: Long) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :playStoryScreenTimeEvent(), title :$title, screenTime = $screenTimeInMillis"
        )
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.EXTEND_SESSION, screenTimeInMillis)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY_SCREEN_TIME, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_PLAY_STORY_SCREEN_TIME, hashMap)
    }

    fun openListPageEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openListPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_LIST_PAGE)


    }

    fun openListPageErrorEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openListPageErrorEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE_ERROR)
        sendAdTraceEvent(AD_TRACE_OPEN_LIST_PAGE_ERROR)

    }

    fun openHomePageErrorEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openHomePageErrorEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_HOME_PAGE_ERROR)
        sendAdTraceEvent(AD_TRACE_OPEN_HOME_PAGE_ERROR)

    }

    fun openHomePageScreenTimeEvent(screenTimeInMillis: Long) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :openHomePageScreenTimeEvent(), screenTime = $screenTimeInMillis"
        )
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.EXTEND_SESSION, screenTimeInMillis)
        }
        sendFirebaseEvent(FIREBASE_OPEN_HOME_PAGE_SCREEN_TIME, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.EXTEND_SESSION] = screenTimeInMillis.toString()
        sendAdTraceEvent(AD_TRACE_OPEN_HOME_PAGE_SCREEN_TIME, hashMap)
    }


    fun clickOnShare(title: String, entityId: Long) {
        Logger.d(ANALYTICS_EVENTS, " :clickOnShare(), title : $title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SHARE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_CLICK_ON_SHARE, hashMap)
    }

    fun clickOnSuggestedStory(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :clickOnSuggestedStory(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SUGGESTED_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_CLICK_ON_SUGGESTED_STORY, hashMap)
    }

    fun sendMobileNumber() {
        Logger.d(ANALYTICS_EVENTS, " :sendMobileNumber()")
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
        sendAdTraceEvent(AD_TRACE_SEND_MOBILE_NUMBER)

    }

    fun selectUserFromList() {
        Logger.d(ANALYTICS_EVENTS, " :selectUserFromList()")
        sendFirebaseEvent(FIREBASE_SELECT_USER_FROM_LIST)
        sendAdTraceEvent(AD_TRACE_SELECT_USER_FROM_LIST)

    }

    fun sendUserInfo() {
        Logger.d(ANALYTICS_EVENTS, " :sendUserInfo()")
        sendFirebaseEvent(FIREBASE_SEND_USER_INFO)
        sendAdTraceEvent(AD_TRACE_SEND_USER_INFO)
    }

    fun sendOtpCode() {
        Logger.d(ANALYTICS_EVENTS, " :sendOtpCode()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE)
        sendAdTraceEvent(AD_TRACE_SEND_OTP_CODE)

    }

    fun getToken() {
        Logger.d(ANALYTICS_EVENTS, " :getToken()")
        sendFirebaseEvent(FIREBASE_GET_TOKEN)
        sendAdTraceEvent(AD_TRACE_GET_TOKEN)
    }

    fun openStoryFromSearchPageEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openStoryFromSearchPageEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_FROM_SEARCH_PAGE, bundle)


        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_OPEN_STORY_FROM_SEARCH_PAGE, hashMap)
    }

    fun openSearchPage() {
        Logger.d(ANALYTICS_EVENTS, " :openSearchPage()")
        sendFirebaseEvent(FIREBASE_OPEN_SEARCH_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_SEARCH_PAGE)
    }

    private fun sendAdTraceEvent(key: String, hashMap: HashMap<String, String>? = null) {
        if (!BuildConfig.DEBUG) {
            AdTrace.trackEvent(AdTraceEvent(key).apply {
                hashMap?.forEach {
                    addEventParameter(it.key, it.value)
                }
            })
        }
    }

    private fun sendFirebaseEvent(key: String, bundle: Bundle? = null) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

}