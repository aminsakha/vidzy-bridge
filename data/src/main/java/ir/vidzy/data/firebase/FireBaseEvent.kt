package ir.vidzy.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceEvent
import ir.kidzy.logger.Logger
import ir.vidzy.data.BuildConfig
import javax.inject.Inject

/**
 * Send event to Firebase and Metrix
 */
class EventManager @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) {
    companion object {
        private const val ANALYTICS_EVENTS = "Events"

        private const val FIREBASE_OPEN_APP_LOGIN_MODE = "click_on_login_button"
        private const val FIREBASE_LOGIN_DEPENDENT_USER = "login_dependent_user"
        private const val FIREBASE_SIGNUP_DEPENDENT_USER = "signup_dependent_user"
        private const val FIREBASE_PLAY_VIDEO = "play_video"
        private const val FIREBASE_OPEN_COLLECTION = "open_collection"
        private const val FIREBASE_OPEN_SEASON = "open_season"
        private const val FIREBASE_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE = "open_subscription_from_profile_page"
        private const val FIREBASE_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE = "open_subscription_from_single_page"
        private const val FIREBASE_CLICK_ON_ABOUT_US = "click_on_about_us_button"
        private const val FIREBASE_CLICK_ON_PRIVACY = "click_on_privacy_policy_button"
        private const val FIREBASE_CLICK_ON_FAVE = "click_on_fave_button"
        private const val FIREBASE_CLICK_ON_SHARE = "click_on_share_button"
        private const val FIREBASE_CLICK_ON_VIDEO = "click_on_video"
        private const val FIREBASE_SELECT_SUBSCRIPTION_TO_BUY = "select_subscription_to_buy"
        private const val FIREBASE_FAILED_PAYMENTS = "failed_payments"
        private const val FIREBASE_SUCCESSFUL_PAYMENTS = "successful_payments"
        private const val FIREBASE_CLICK_ON_PAY_BY_CREDIT = "click_on_pay_by_credit"
        private const val FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_BUTTON = "click_on_buy_subscription_button"
        private const val FIREBASE_SEND_MOBILE_NUMBER = "send_mobile_number"
        private const val FIREBASE_SELECT_USER_FROM_LIST = "select_user_from_list"
        private const val FIREBASE_SEND_USER_INFO = "send_user_info"
        private const val FIREBASE_SEND_OTP_CODE = "send_OTP_code"
        private const val FIREBASE_GET_TOKEN = "get_token"


        // Metrix
        private const val METRIX_OPEN_APP_LOGIN_MODE = "1zl7ea"
        private const val METRIX_LOGIN_DEPENDENT_USER = "0yftu2"
        private const val METRIX_SIGNUP_DEPENDENT_USER = "ju8n7s"
        private const val METRIX_PLAY_VIDEO = "mvc3jq"
        private const val METRIX_OPEN_COLLECTION = "i2hq9n"
        private const val METRIX_OPEN_SEASON = "ax34yv"
        private const val METRIX_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE = "v3i9ma"
        private const val METRIX_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE = "0jeg8l"
        private const val METRIX_CLICK_ON_ABOUT_US = "v6ynv5"
        private const val METRIX_CLICK_ON_PRIVACY = "wscec4"
        private const val METRIX_CLICK_ON_FAVE = "prx3go"
        private const val METRIX_CLICK_ON_SHARE = "a7so2p"
        private const val METRIX_CLICK_ON_VIDEO = "l83yub"
        private const val METRIX_SELECT_SUBSCRIPTION_TO_BUY = "fst75n"
        private const val METRIX_FAILED_PAYMENTS = "cj7ce7"
        private const val METRIX_SUCCESSFUL_PAYMENTS = "z4gyzv"
        private const val METRIX_CLICK_ON_PAY_BY_CREDIT = "dkt2ze"
        private const val METRIX_CLICK_ON_BUY_SUBSCRIPTION_BUTTON = "8al1fb"
        private const val METRIX_SEND_MOBILE_NUMBER = "z9yjx6"
        private const val METRIX_SELECT_USER_FROM_LIST = "4r2nu4"
        private const val METRIX_SEND_USER_INFO = "n2zsh4"
        private const val METRIX_SEND_OTP_CODE = "h1ut6c"
        private const val METRIX_GET_TOKEN = "b1fx7n"
    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS," :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        sendAdTraceEvent(METRIX_LOGIN_DEPENDENT_USER)
    }

    fun signupAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS," :registerAsDependentUser()")
        sendFirebaseEvent(FIREBASE_SIGNUP_DEPENDENT_USER)
        sendAdTraceEvent(METRIX_SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        Logger.d(ANALYTICS_EVENTS," :clickOnAboutUs()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_ABOUT_US)
        sendAdTraceEvent(METRIX_CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        Logger.d(ANALYTICS_EVENTS," :clickOnAboutUsOnPrivacy()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PRIVACY)
        sendAdTraceEvent(METRIX_CLICK_ON_PRIVACY)
    }

    fun playVideoEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :playVideoEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_PLAY_VIDEO, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(METRIX_PLAY_VIDEO, hashMap)
    }

    fun openCollectionEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openCollectionEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_OPEN_COLLECTION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(METRIX_OPEN_COLLECTION, hashMap)
    }

    fun openSeasonEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openSeasonEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_OPEN_SEASON, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(METRIX_OPEN_SEASON, hashMap)
    }


    fun openSubscriptionFromProfilePage() {
        Logger.d(ANALYTICS_EVENTS," :openSubscriptionFromProfilePage()")
        sendFirebaseEvent(FIREBASE_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE)
        sendAdTraceEvent(METRIX_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE)
    }

    fun openSubscriptionFromSinglePage() {
        Logger.d(ANALYTICS_EVENTS," :openSubscriptionFromSinglePage()")
        sendFirebaseEvent(FIREBASE_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE)
        sendAdTraceEvent(METRIX_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE)
    }

    fun openAppLoginMode() {
        Logger.d(ANALYTICS_EVENTS," :openAppLoginMode()")
        sendFirebaseEvent(FIREBASE_OPEN_APP_LOGIN_MODE)
        sendAdTraceEvent(METRIX_OPEN_APP_LOGIN_MODE)
    }

    fun clickOnFave(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnFave(), title : $title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_FAVE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(METRIX_CLICK_ON_FAVE , hashMap)
    }

    fun clickOnShare(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnShare(), title : $title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SHARE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(METRIX_CLICK_ON_SHARE, hashMap)
    }

    fun clickOnVideo(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnVideo(), title : $title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_VIDEO, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(METRIX_CLICK_ON_VIDEO, hashMap)
    }

    fun selectSubscriptionToBuy() {
        Logger.d(ANALYTICS_EVENTS," :selectSubscriptionToBuy()")
        sendFirebaseEvent(FIREBASE_SELECT_SUBSCRIPTION_TO_BUY)
        sendAdTraceEvent(METRIX_SELECT_SUBSCRIPTION_TO_BUY)
    }

    fun failedPayments() {
        Logger.d(ANALYTICS_EVENTS," :failedPayments()")
        sendFirebaseEvent(FIREBASE_FAILED_PAYMENTS)
        sendAdTraceEvent(METRIX_FAILED_PAYMENTS)
    }

    fun successfulPayments() {
        Logger.d(ANALYTICS_EVENTS," :successfulPayments()")
        sendFirebaseEvent(FIREBASE_SUCCESSFUL_PAYMENTS)
        sendAdTraceEvent(METRIX_SUCCESSFUL_PAYMENTS)
    }

    fun clickOnPayByCredit() {
        Logger.d(ANALYTICS_EVENTS," :clickOnPayByCredit()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PAY_BY_CREDIT)
        sendAdTraceEvent(METRIX_CLICK_ON_PAY_BY_CREDIT)
    }

    fun clickOnBuySubscriptionButton() {
        Logger.d(ANALYTICS_EVENTS," :clickOnBuySubscriptionButton()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_BUTTON)
        sendAdTraceEvent(METRIX_CLICK_ON_BUY_SUBSCRIPTION_BUTTON)
    }

    fun sendMobileNumber() {
        Logger.d(ANALYTICS_EVENTS," :sendMobileNumber()")
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
        sendAdTraceEvent(METRIX_SEND_MOBILE_NUMBER)
    }

    fun selectUserFromList() {
        Logger.d(ANALYTICS_EVENTS," :selectUserFromList()")
        sendFirebaseEvent(FIREBASE_SELECT_USER_FROM_LIST)
        sendAdTraceEvent(METRIX_SELECT_USER_FROM_LIST)
    }

    fun sendUserInfo() {
        Logger.d(ANALYTICS_EVENTS," :sendUserInfo()")
        sendFirebaseEvent(FIREBASE_SEND_USER_INFO)
        sendAdTraceEvent(METRIX_SEND_USER_INFO)
    }

    fun sendOtpCode() {
        Logger.d(ANALYTICS_EVENTS," :sendOtpCode()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE)
        sendAdTraceEvent(METRIX_SEND_OTP_CODE)
    }

    fun getToken() {
        Logger.d(ANALYTICS_EVENTS," :getToken()")
        sendFirebaseEvent(FIREBASE_GET_TOKEN)
        sendAdTraceEvent(METRIX_GET_TOKEN)
    }


    private fun sendAdTraceEvent(key: String, hashMap: HashMap<String, String>? = null) {
        if (!BuildConfig.DEBUG) {
            AdTrace.trackEvent(AdTraceEvent(key).apply {
                setEventValue(hashMap.toString())
            })
        }
    }

    private fun sendFirebaseEvent(key: String, bundle: Bundle? = null) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

}