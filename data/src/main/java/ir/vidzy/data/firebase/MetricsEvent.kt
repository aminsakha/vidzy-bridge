package ir.vidzy.data.firebase

import com.google.firebase.analytics.FirebaseAnalytics
import ir.kidzy.logger.Logger
import ir.metrix.Metrix
import ir.vidzy.data.BuildConfig

class MetricsEvent {

    companion object {
        private const val ANALYTICS_EVENTS = "metrix event"
        private const val OPEN_APP_LOGIN_MODE = "fyqgl"
        private const val LOGIN_DEPENDENT_USER = "ibopl"
        private const val SIGNUP_DEPENDENT_USER = "exaxq"
        private const val PLAY_VIDEO = "cetgx"
        private const val OPEN_COLLECTION = "ubbet"
        private const val OPEN_SEASON = "hcbnc"
        private const val OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE = "frxgj"
        private const val OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE = "ieeby"
        private const val CLICK_ON_ABOUT_US = "tnoah"
        private const val CLICK_ON_PRIVACY = "kvicp"
        private const val CLICK_ON_FAVE = "fcldm"
        private const val CLICK_ON_SHARE = "lzkfq"
        private const val CLICK_ON_VIDEO = "vjtfk"
        private const val SELECT_SUBSCRIPTION_TO_BUY = "yijzi"
        private const val FAILED_PAYMENTS = "nvxwy"
        private const val SUCCESSFUL_PAYMENTS = "jbyru"
        private const val CLICK_ON_PAY_BY_CREDIT = "dqnhl"
        private const val CLICK_ON_BUY_SUBSCRIPTION_BUTTON = "nmrur"
        private const val SEND_MOBILE_NUMBER = "gambr"
        private const val SELECT_USER_FROM_LIST = "kkyvo"
        private const val SEND_USER_INFO = "ypgpq"
        private const val SEND_OTP_CODE = "cksma"
        private const val GET_TOKEN = "gepos"
    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS," :loginAsDependentUser()")
        sentEvent(LOGIN_DEPENDENT_USER)
    }

    fun signupAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS," :registerAsDependentUser()")
        sentEvent(SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        Logger.d(ANALYTICS_EVENTS," :clickOnAboutUs()")
        sentEvent(CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        Logger.d(ANALYTICS_EVENTS," :clickOnAboutUsOnPrivacy()")
        sentEvent(CLICK_ON_PRIVACY)
    }

    fun playVideoEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :playVideoEvent(), title :$title")
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(PLAY_VIDEO, hashMap)
    }

    fun openCollectionEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openCollectionEvent(), title :$title")
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(OPEN_COLLECTION, hashMap)
    }

    fun openSeasonEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openSeasonEvent(), title :$title")
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(OPEN_SEASON, hashMap)
    }

    fun openSubscriptionFromProfilePage() {
        Logger.d(ANALYTICS_EVENTS," :openSubscriptionFromProfilePage()")
        sentEvent(OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE)
    }

    fun openSubscriptionFromSinglePage() {
        Logger.d(ANALYTICS_EVENTS," :openSubscriptionFromSinglePage()")
        sentEvent(OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE)
    }

    fun openAppLoginMode() {
        Logger.d(ANALYTICS_EVENTS," :openAppLoginMode()")
        sentEvent(OPEN_APP_LOGIN_MODE)
    }

    fun clickOnFave(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnFave(), title : $title")
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(CLICK_ON_FAVE, hashMap)
    }

    fun clickOnShare(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnShare(), title : $title")
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(CLICK_ON_SHARE, hashMap)
    }

    fun clickOnVideo(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnVideo(), title : $title")
        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sentEvent(CLICK_ON_VIDEO, hashMap)
    }

    fun selectSubscriptionToBuy() {
        Logger.d(ANALYTICS_EVENTS," :selectSubscriptionToBuy()")
        sentEvent(SELECT_SUBSCRIPTION_TO_BUY)
    }

    fun failedPayments() {
        Logger.d(ANALYTICS_EVENTS," :failedPayments()")
        sentEvent(FAILED_PAYMENTS)
    }

    fun successfulPayments() {
        Logger.d(ANALYTICS_EVENTS," :successfulPayments()")
        sentEvent(SUCCESSFUL_PAYMENTS)
    }

    fun clickOnPayByCredit() {
        Logger.d(ANALYTICS_EVENTS," :clickOnPayByCredit()")
        sentEvent(CLICK_ON_PAY_BY_CREDIT)
    }

    fun clickOnBuySubscriptionButton() {
        Logger.d(ANALYTICS_EVENTS," :clickOnBuySubscriptionButton()")
        sentEvent(CLICK_ON_BUY_SUBSCRIPTION_BUTTON)
    }

    fun sendMobileNumber() {
        Logger.d(ANALYTICS_EVENTS," :sendMobileNumber()")
        sentEvent(SEND_MOBILE_NUMBER)
    }

    fun selectUserFromList() {
        Logger.d(ANALYTICS_EVENTS," :selectUserFromList()")
        sentEvent(SELECT_USER_FROM_LIST)
    }

    fun sendUserInfo() {
        Logger.d(ANALYTICS_EVENTS," :sendUserInfo()")
        sentEvent(SEND_USER_INFO)
    }

    fun sendOtpCode() {
        Logger.d(ANALYTICS_EVENTS," :sendOtpCode()")
        sentEvent(SEND_OTP_CODE)
    }

    fun getToken() {
        Logger.d(ANALYTICS_EVENTS," :getToken()")
        sentEvent(GET_TOKEN)
    }


    private fun sentEvent(key: String, hashMap: HashMap<String, String>? = null) {
        if (!BuildConfig.DEBUG) {
            Metrix.newEvent(key, hashMap)
        }
    }


}