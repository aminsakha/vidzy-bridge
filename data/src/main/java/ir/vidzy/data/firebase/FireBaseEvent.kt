package ir.vidzy.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ir.kidzy.logger.Logger
import ir.vidzy.data.BuildConfig
import javax.inject.Inject

class FirebaseEvent @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) {
    companion object {
        private const val ANALYTICS_EVENTS = "firebase event"
        private const val OPEN_APP_LOGIN_MODE = "click_on_login_button"
        private const val LOGIN_DEPENDENT_USER = "login_dependent_user"
        private const val SIGNUP_DEPENDENT_USER = "signup_dependent_user"
        private const val PLAY_VIDEO = "play_video"
        private const val OPEN_COLLECTION = "open_collection"
        private const val OPEN_SEASON = "open_season"
        private const val OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE = "open_subscription_from_profile_page"
        private const val OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE = "open_subscription_from_single_page"
        private const val CLICK_ON_ABOUT_US = "click_on_about_us_button"
        private const val CLICK_ON_PRIVACY = "click_on_privacy_policy_button"
        private const val CLICK_ON_FAVE = "click_on_fave_button"
        private const val CLICK_ON_SHARE = "click_on_share_button"
        private const val CLICK_ON_VIDEO = "click_on_video"
        private const val SELECT_SUBSCRIPTION_TO_BUY = "select_subscription_to_buy"
        private const val FAILED_PAYMENTS = "failed_payments"
        private const val SUCCESSFUL_PAYMENTS = "successful_payments"
        private const val CLICK_ON_PAY_BY_CREDIT = "click_on_pay_by_credit"
        private const val CLICK_ON_BUY_SUBSCRIPTION_BUTTON = "click_on_buy_subscription_button"

        private const val SEND_MOBILE_NUMBER = "send_mobile_number"
        private const val SELECT_USER_FROM_LIST = "select_user_from_list"
        private const val SEND_USER_INFO = "send_user_info"
        private const val SEND_OTP_CODE = "send_OTP_code"
        private const val GET_TOKEN = "get_token"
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
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(PLAY_VIDEO, bundle)
    }

    fun openCollectionEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openCollectionEvent(), title :$title")
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(OPEN_COLLECTION, bundle)
    }

    fun openSeasonEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS," :openSeasonEvent(), title :$title")
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(OPEN_SEASON, bundle)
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
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(CLICK_ON_FAVE, bundle)
    }

    fun clickOnShare(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnShare(), title : $title")
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(CLICK_ON_SHARE, bundle)
    }

    fun clickOnVideo(title: String) {
        Logger.d(ANALYTICS_EVENTS," :clickOnVideo(), title : $title")
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        sentEvent(CLICK_ON_VIDEO, bundle)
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

    private fun sentEvent(key: String, bundle: Bundle? = null) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

}