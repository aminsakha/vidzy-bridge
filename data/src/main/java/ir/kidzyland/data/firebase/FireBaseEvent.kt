package ir.kidzyland.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import ir.metrix.Metrix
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
        private const val FIREBASE_OPEN_LIST_ERROR = "open_list_page_error"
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


        // Metrix
/*        private const val METRIX_OPEN_APP_LOGIN_MODE = "fyqgl"
        private const val METRIX_LOGIN_DEPENDENT_USER = "ibopl"
        private const val METRIX_SIGNUP_DEPENDENT_USER = "exaxq"
        private const val METRIX_PLAY_STORY = "cetgx"
        private const val METRIX_OPEN_LIST = "hcbnc"
        private const val METRIX_CLICK_ON_ABOUT_US = "tnoah"
        private const val METRIX_CLICK_ON_PRIVACY = "kvicp"
        private const val METRIX_CLICK_ON_FAVE = "fcldm"
        private const val METRIX_CLICK_ON_SHARE = "lzkfq"
        private const val METRIX_CLICK_ON_STORY = "vjtfk"
        private const val METRIX_SEND_MOBILE_NUMBER = "gambr"
        private const val METRIX_SELECT_USER_FROM_LIST = "kkyvo"
        private const val METRIX_SEND_USER_INFO = "ypgpq"
        private const val METRIX_SEND_OTP_CODE = "cksma"
        private const val METRIX_GET_TOKEN = "gepos"*/
    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        //sendMetrixEvent(METRIX_LOGIN_DEPENDENT_USER)
    }

    fun signupAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :registerAsDependentUser()")
        sendFirebaseEvent(FIREBASE_SIGNUP_DEPENDENT_USER)
        //sendMetrixEvent(METRIX_SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnAboutUs()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_ABOUT_US)
        //sendMetrixEvent(METRIX_CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnAboutUsOnPrivacy()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PRIVACY)
        //sendMetrixEvent(METRIX_CLICK_ON_PRIVACY)
    }

    fun playVideoEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playVideoEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_PLAY_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        //sendMetrixEvent(METRIX_PLAY_STORY, hashMap)
    }


    fun openListPageEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openListPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE)

//        val hashMap = HashMap<String, String>()
//        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
//        sendMetrixEvent(METRIX_OPEN_LIST, hashMap)
    }


/*    fun openAppLoginMode() {
        Logger.d(ANALYTICS_EVENTS," :openAppLoginMode()")
        sendFirebaseEvent(FIREBASE_OPEN_APP_LOGIN_MODE)
        //sendMetrixEvent(METRIX_OPEN_APP_LOGIN_MODE)
    }*/

    fun clickOnShare(title: String, entityId: Long) {
        Logger.d(ANALYTICS_EVENTS, " :clickOnShare(), title : $title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SHARE, bundle)

//        val hashMap = HashMap<String, String>()
//        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
//        sendMetrixEvent(METRIX_CLICK_ON_SHARE, hashMap)
    }

    fun sendMobileNumber() {
        Logger.d(ANALYTICS_EVENTS, " :sendMobileNumber()")
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
        //sendMetrixEvent(METRIX_SEND_MOBILE_NUMBER)
    }

    fun selectUserFromList() {
        Logger.d(ANALYTICS_EVENTS, " :selectUserFromList()")
        sendFirebaseEvent(FIREBASE_SELECT_USER_FROM_LIST)
        //sendMetrixEvent(METRIX_SELECT_USER_FROM_LIST)
    }

    fun sendUserInfo() {
        Logger.d(ANALYTICS_EVENTS, " :sendUserInfo()")
        sendFirebaseEvent(FIREBASE_SEND_USER_INFO)
        //sendMetrixEvent(METRIX_SEND_USER_INFO)
    }

    fun sendOtpCode() {
        Logger.d(ANALYTICS_EVENTS, " :sendOtpCode()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE)
        //sendMetrixEvent(METRIX_SEND_OTP_CODE)
    }

    fun getToken() {
        Logger.d(ANALYTICS_EVENTS, " :getToken()")
        sendFirebaseEvent(FIREBASE_GET_TOKEN)
        //sendMetrixEvent(METRIX_GET_TOKEN)
    }


    private fun sendMetrixEvent(key: String, hashMap: HashMap<String, String>? = null) {
        if (!BuildConfig.DEBUG) {
            Metrix.newEvent(key, hashMap)
        }
    }

    private fun sendFirebaseEvent(key: String, bundle: Bundle? = null) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

}