package ir.vidzy.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ir.kidzy.logger.Logger
import ir.metrix.Metrix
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
        private const val METRIX_OPEN_APP_LOGIN_MODE = "fyqgl"
        private const val METRIX_LOGIN_DEPENDENT_USER = "ibopl"
        private const val METRIX_SIGNUP_DEPENDENT_USER = "exaxq"
        private const val METRIX_PLAY_VIDEO = "cetgx"
        private const val METRIX_OPEN_COLLECTION = "ubbet"
        private const val METRIX_OPEN_SEASON = "hcbnc"
        private const val METRIX_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE = "frxgj"
        private const val METRIX_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE = "ieeby"
        private const val METRIX_CLICK_ON_ABOUT_US = "tnoah"
        private const val METRIX_CLICK_ON_PRIVACY = "kvicp"
        private const val METRIX_CLICK_ON_FAVE = "fcldm"
        private const val METRIX_CLICK_ON_SHARE = "lzkfq"
        private const val METRIX_CLICK_ON_VIDEO = "vjtfk"
        private const val METRIX_SELECT_SUBSCRIPTION_TO_BUY = "yijzi"
        private const val METRIX_FAILED_PAYMENTS = "nvxwy"
        private const val METRIX_SUCCESSFUL_PAYMENTS = "jbyru"
        private const val METRIX_CLICK_ON_PAY_BY_CREDIT = "dqnhl"
        private const val METRIX_CLICK_ON_BUY_SUBSCRIPTION_BUTTON = "nmrur"
        private const val METRIX_SEND_MOBILE_NUMBER = "gambr"
        private const val METRIX_SELECT_USER_FROM_LIST = "kkyvo"
        private const val METRIX_SEND_USER_INFO = "ypgpq"
        private const val METRIX_SEND_OTP_CODE = "cksma"
        private const val METRIX_GET_TOKEN = "gepos"
    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS," :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        sendMetrixEvent(METRIX_LOGIN_DEPENDENT_USER)
    }

    fun signupAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS," :registerAsDependentUser()")
        sendFirebaseEvent(FIREBASE_SIGNUP_DEPENDENT_USER)
        sendMetrixEvent(METRIX_SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        Logger.d(ANALYTICS_EVENTS," :clickOnAboutUs()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_ABOUT_US)
        sendMetrixEvent(METRIX_CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        Logger.d(ANALYTICS_EVENTS," :clickOnAboutUsOnPrivacy()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PRIVACY)
        sendMetrixEvent(METRIX_CLICK_ON_PRIVACY)
    }

    fun playVideoEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :playVideoEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_PLAY_VIDEO, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendMetrixEvent(METRIX_PLAY_VIDEO, hashMap)
    }

    fun openCollectionEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openCollectionEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_OPEN_COLLECTION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendMetrixEvent(METRIX_OPEN_COLLECTION, hashMap)
    }

    fun openSeasonEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openSeasonEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_OPEN_SEASON, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendMetrixEvent(METRIX_OPEN_SEASON, hashMap)
    }


    fun openSubscriptionFromProfilePage() {
        Logger.d(ANALYTICS_EVENTS," :openSubscriptionFromProfilePage()")
        sendFirebaseEvent(FIREBASE_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE)
        sendMetrixEvent(METRIX_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE)
    }

    fun openSubscriptionFromSinglePage() {
        Logger.d(ANALYTICS_EVENTS," :openSubscriptionFromSinglePage()")
        sendFirebaseEvent(FIREBASE_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE)
        sendMetrixEvent(METRIX_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE)
    }

    fun openAppLoginMode() {
        Logger.d(ANALYTICS_EVENTS," :openAppLoginMode()")
        sendFirebaseEvent(FIREBASE_OPEN_APP_LOGIN_MODE)
        sendMetrixEvent(METRIX_OPEN_APP_LOGIN_MODE)
    }

    fun clickOnFave(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnFave(), title : $title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_FAVE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendMetrixEvent(METRIX_CLICK_ON_FAVE , hashMap)
    }

    fun clickOnShare(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnShare(), title : $title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SHARE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendMetrixEvent(METRIX_CLICK_ON_SHARE, hashMap)
    }

    fun clickOnVideo(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnVideo(), title : $title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_VIDEO, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendMetrixEvent(METRIX_CLICK_ON_VIDEO, hashMap)
    }

    fun selectSubscriptionToBuy() {
        Logger.d(ANALYTICS_EVENTS," :selectSubscriptionToBuy()")
        sendFirebaseEvent(FIREBASE_SELECT_SUBSCRIPTION_TO_BUY)
        sendMetrixEvent(METRIX_SELECT_SUBSCRIPTION_TO_BUY)
    }

    fun failedPayments() {
        Logger.d(ANALYTICS_EVENTS," :failedPayments()")
        sendFirebaseEvent(FIREBASE_FAILED_PAYMENTS)
        sendMetrixEvent(METRIX_FAILED_PAYMENTS)
    }

    fun successfulPayments() {
        Logger.d(ANALYTICS_EVENTS," :successfulPayments()")
        sendFirebaseEvent(FIREBASE_SUCCESSFUL_PAYMENTS)
        sendMetrixEvent(METRIX_SUCCESSFUL_PAYMENTS)
    }

    fun clickOnPayByCredit() {
        Logger.d(ANALYTICS_EVENTS," :clickOnPayByCredit()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PAY_BY_CREDIT)
        sendMetrixEvent(METRIX_CLICK_ON_PAY_BY_CREDIT)
    }

    fun clickOnBuySubscriptionButton() {
        Logger.d(ANALYTICS_EVENTS," :clickOnBuySubscriptionButton()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_BUTTON)
        sendMetrixEvent(METRIX_CLICK_ON_BUY_SUBSCRIPTION_BUTTON)
    }

    fun sendMobileNumber() {
        Logger.d(ANALYTICS_EVENTS," :sendMobileNumber()")
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
        sendMetrixEvent(METRIX_SEND_MOBILE_NUMBER)
    }

    fun selectUserFromList() {
        Logger.d(ANALYTICS_EVENTS," :selectUserFromList()")
        sendFirebaseEvent(FIREBASE_SELECT_USER_FROM_LIST)
        sendMetrixEvent(METRIX_SELECT_USER_FROM_LIST)
    }

    fun sendUserInfo() {
        Logger.d(ANALYTICS_EVENTS," :sendUserInfo()")
        sendFirebaseEvent(FIREBASE_SEND_USER_INFO)
        sendMetrixEvent(METRIX_SEND_USER_INFO)
    }

    fun sendOtpCode() {
        Logger.d(ANALYTICS_EVENTS," :sendOtpCode()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE)
        sendMetrixEvent(METRIX_SEND_OTP_CODE)
    }

    fun getToken() {
        Logger.d(ANALYTICS_EVENTS," :getToken()")
        sendFirebaseEvent(FIREBASE_GET_TOKEN)
        sendMetrixEvent(METRIX_GET_TOKEN)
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