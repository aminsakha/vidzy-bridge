package ir.vidzy.data.firebase


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceEvent
import ir.kidzy.logger.Logger
import ir.vidzy.data.BuildConfig
import ir.vidzy.domain.model.ProductType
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
        private const val FIREBASE_CLICK_ON_PLAY_VIDEO_BUTTON = "click_on_play_video_button"
        private const val FIREBASE_VIDEO_ERROR = "play_video_error"
        private const val FIREBASE_VIDEO_END = "play_video_end"
        private const val FIREBASE_OPEN_COLLECTION = "open_collection"
        private const val FIREBASE_CLICK_ON_SEASON_DETAIL = "click_on_season_detail"
        private const val FIREBASE_OPEN_SEASON = "open_season"
        private const val FIREBASE_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE =
            "open_subscription_from_profile_page"
        private const val FIREBASE_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE =
            "open_subscription_from_single_page"
        private const val FIREBASE_CLICK_ON_ABOUT_US = "click_on_about_us_button"
        private const val FIREBASE_CLICK_ON_PRIVACY = "click_on_privacy_policy_button"
        private const val FIREBASE_CLICK_ON_BANNER = "click_on_banner"
        private const val FIREBASE_SHOW_PROMOTION_BANNER = "show_promotion_banner"
        private const val FIREBASE_END_VIDEO_PROMOTION_BANNER = "end_video_promotion_banner"
        private const val FIREBASE_CLICK_ON_FAVE = "click_on_fave_button"
        private const val FIREBASE_CLICK_ON_SHARE = "click_on_share_button"
        private const val FIREBASE_CLICK_ON_VIDEO = "click_on_video"
        private const val FIREBASE_CLICK_ON_VIDEO_SEARCH_PAGE = "click_on_video_search_page"
        private const val FIREBASE_SELECT_SUBSCRIPTION_TO_BUY = "select_subscription_to_buy"
        private const val FIREBASE_FAILED_PAYMENTS = "failed_payments"
        private const val FIREBASE_SUCCESSFUL_PAYMENTS = "successful_payments"
        private const val FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_BUTTON =
            "click_on_buy_subscription_button"
        private const val FIREBASE_ENTER_PURCHASE_HISTORY =
            "enter_purchase_history_page"
        private const val FIREBASE_SEND_MOBILE_NUMBER = "send_mobile_number"
        private const val FIREBASE_LOGIN_AS_ADULT = "login_as_adult"
        private const val FIREBASE_LOGIN_AS_ONLY_CHILD = "login_as_only_child"
        private const val FIREBASE_SELECT_FROM_CHILDREN = "select_from_children"
        private const val FIREBASE_CLICK_ON_SWITCH_ACCOUNT = "click_on_switch_account"
        private const val FIREBASE_CHILD_SWITCHED_SUCCESSFUL = "child_switch_successful"
        private const val FIREBASE_SEND_OTP_CODE = "send_OTP_code"
        private const val FIREBASE_ENTER_SEARCH_ACTIVITY = "enter_search_activity"
        private const val FIREBASE_ENTER_FAVOURITE_ACTIVITY = "enter_favourite_activity"
        private const val FIREBASE_ENTER_COLLECTION_ACTIVITY = "enter_collection_activity"
        private const val FIREBASE_ENTER_COLLECTION_ACTIVITY_BANNER =
            "enter_collection_activity_banner"
        private const val FIREBASE_ENTER_COLLECTION_ACTIVITY_NOT_BANNER =
            "enter_collection_activity_not_banner"
        private const val FIREBASE_COLLECTION_AGE_RANGE_CLICK_NOT_BANNER =
            "collection_age_range_click_not_banner"
        private const val FIREBASE_COLLECTION_AGE_RANGE_CLICK_BANNER =
            "collection_age_range_click_banner"
        private const val FIREBASE_MOVIE_AGE_RANGE_CLICK =
            "movie_age_range_click"
        private const val FIREBASE_SUBSCRIPTION_IS_BOUGHT = "subscription_is_bought"
        private const val FIREBASE_SUBSCRIPTION_IS_NOT_SUCCESSFUL = "payment_not_successful"
        private const val FIREBASE_HOME_SCREEN_END_LIST = "home_screen_end_list"
        private const val FIREBASE_COLLECTION_SCREEN_END_LIST = "collection_screen_end_list"
        private const val FIREBASE_CHARACTERS_LIST_END_LIST = "characters_list_end_list"
        private const val FIREBASE_ENTER_CHARACTER_DATA_ACTIVITY = "enter_data_character_activity"
        private const val FIREBASE_CLICK_ON_HOME_BANNER = "click_on_home_banner"
        private const val FIREBASE_SCROLLED_TO_END_HOME_BANNER_LIST = "home_banner_end_list"
        private const val FIREBASE_CLICK_ON_PREMIUM_ICON_HOME_PAGE =
            "click_on_premium_icon_home_page"
        private const val FIREBASE_CLICK_ON_DOWNLOAD_ICON_HOME_PAGE =
            "click_on_download_navigation"
        private const val FIREBASE_CLICK_ON_HOME_ICON_NAVIGATION =
            "click_on_home_navigation"
        private const val FIREBASE_CLICK_ON_PROFILE_ICON_HOME_PAGE =
            "click_on_profile_navigation"
        private const val FIREBASE_CLICK_ON_DOWNLOAD_ICON_SINGLE_PAGE =
            "click_on_download_icon_single_page"
        private const val FIREBASE_CLICK_ON_TEASER_SINGLE_PAGE =
            "click_on_teaser_single_page"
        private const val FIREBASE_AUTO_PLAY_TEASER =
            "auto_play_teaser"
        private const val FIREBASE_ENTER_SINGLE_PAGE =
            "enter_single_page"
        private const val FIREBASE_CLICK_ON_INTERNAL_DOWNLOAD_ICON_SINGLE_PAGE =
            "click_on_inner_dl_icon_single_page"
        private const val FIREBASE_CLICK_ON_SEE_SUBSCRIPTIONS_LIST =
            "click_on_see_subscriptions_list"
        private const val FIREBASE_CLICK_ON_SUBSCRIPTION_PLAN = "click_on_subscription_plan"
        private const val FIREBASE_CLICK_ON_PLAY_DOWNLOADED_VIDEO =
            "click_on_play_download_page"
        private const val FIREBASE_CLICK_ON_REMOVE_DOWNLOADED_VIDEO =
            "click_on_remove_download_page"
        private const val FIREBASE_CLICK_ON_RESUME_DOWNLOADING_VIDEO =
            "click_on_resume_downloading_video"
        private const val FIREBASE_CLICK_ON_PAUSE_DOWNLOADING_VIDEO =
            "click_on_pause_downloading_video"
        private const val FIREBASE_CLICK_ON_FILM_BANNER = "click_on_film_banner"
        private const val FIREBASE_CLICK_ON_FILM_ICON_HOME_PAGE = "click_on_film_icon_home_page"
        private const val FIREBASE_CLICK_ON_Collection_ICON_HOME_PAGE =
            "click_on_collection_icon_home_page"
        private const val FIREBASE_CLICK_ON_SKIPP_ADS_SINGLE_PAGE = "click_on_skipp_ads_single_page"
        private const val FIREBASE_CLICK_ON_ADS_LINK_SINGLE_PAGE = "click_on_ads_link_single_page"
        private const val FIREBASE_END_ADS_SINGLE_PAGE = "end_ads_single_page"
        private const val FIREBASE_CLICK_ON_SEARCH_ICON_HOME_PAGE = "click_on_search_icon_home_page"
        private const val FIREBASE_CLICK_ON_SEARCH_BOX_SINGLE_PAGE =
            "click_on_search_box_single_page"
        private const val FIREBASE_VOICE_SEARCH_KEYWORD =
            "voice_search_keyword"
        private const val FIREBASE_CLICK_ON_YES_PREMIUM_TIME_DIALOG =
            "click_on_yes_premium_time_dialog"
        private const val FIREBASE_CLICK_ON_NO_PREMIUM_TIME_DIALOG =
            "click_on_no_premium_time_dialog"
        private const val FIREBASE_CLICK_ON_NO_PREMIUM_DOWNLOAD_DIALOG =
            "click_on_no_premium_download_dialog"
        private const val FIREBASE_CLICK_ON_YES_PREMIUM_DOWNLOAD_DIALOG =
            "click_on_yes_premium_download_dialog"
        private const val FIREBASE_CLICK_ON_VOUCHER_BUTTON = "click_on_voucher_button"
        private const val FIREBASE_CHECK_VOUCHER_SUCCESSFUL = "check_voucher_successful"
        private const val FIREBASE_CHECK_VOUCHER_FAILED = "check_voucher_failed"
        private const val FIREBASE_BUYING_SUBSCRIPTION_IS_SUCCESSFUL =
            "buying_subscription_is_successful"
        private const val FIREBASE_BUYING_SUBSCRIPTION_IS_NOT_SUCCESSFUL =
            "buying_subscription_is_not_successful"
        private const val FIREBASE_CLICK_ON_RELATED_VIDEO = "click_on_related_video"
        private const val FIREBASE_CLICK_ON_YES_UPDATE_DIALOG = "click_on_yes_update_dialog"
        private const val FIREBASE_CLICK_ON_NO_UPDATE_DIALOG = "click_on_no_update_dialog"
        private const val FIREBASE_DOWNLOAD_SPEED = "download_speed"
        private const val FIREBASE_DOWNLOAD_ERROR = "download_error"
        private const val FIREBASE_DOWNLOAD_START = "download_start"
        private const val FIREBASE_DOWNLOAD_COMPLETE = "download_complete"
        private const val FIREBASE_SUCCESS_OTP_EVENT = "success_confirm_otp"
        private const val FIREBASE_GET_CHILDREN = "success_get_children"
        private const val FIREBASE_ENTER_PROFILE_PAGE = "enter_profile_page"
        private const val FIREBASE_CLICK_ON_COLLECTION_FREEMIUM_DIALOG =
            "click_on_collection_freemium_dialog"
        private const val FIREBASE_CLICK_ON_FILM_FREEMIUM_DIALOG = "click_on_film_freemium_dialog"
        private const val FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_FINISH_EPISODE_FREEMIUM_DIALOG =
            "click_buy_sub_finish_ep_freemium_dlg"
        private const val FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_FINISH_FILM_FREEMIUM_DIALOG =
            "click_buy_sub_finish_film_freemium_dlg"

        //setting
        private const val FIREBASE_CLICK_ON_SETTING_ICON_PROFILE_PAGE =
            "click_on_setting_icon_profile_page"
        private const val FIREBASE_CLICK_ON_PARENT_SETTING_ICON_PROFILE_PAGE =
            "click_parent_setting_icn_profile_page"
        private const val FIREBASE_SHOW_ENTER_PASS_DIALOG =
            "show_enter_pass_dialog"
        private const val FIREBASE_WRONG_PASS_MULTIPLE_SETTING_PAGE =
            "wrong_pass_multiple_setting_page"
        private const val FIREBASE_CORRECT_PASS_MULTIPLE_SETTING_PAGE =
            "correct_pass_multiple_setting_page"
        private const val FIREBASE_WRONG_PASS_CUSTOM_SETTING_PAGE = "wrong_pass_custom_setting_page"
        private const val FIREBASE_CORRECT_PASS_CUSTOM_SETTING_PAGE =
            "correct_pass_custom_setting_page"
        private const val FIREBASE_CLICK_ON_REPORT_ICON_SETTING_PAGE =
            "click_on_report_icon_setting_page"
        private const val FIREBASE_CLICK_ON_SET_PASS_ICON_SETTING_PAGE =
            "click_on_set_pass_icon_setting_page"
        private const val FIREBASE_CLICK_ON_TIMER_ICON_SETTING_PAGE =
            "click_on_timer_icon_setting_page"
        private const val FIREBASE_CLICK_ON_SAVE_REPORT_SETTING_PAGE =
            "click_on_save_report_setting_page"
        private const val FIREBASE_VOICE_SEARCH_MOVIES_PAGE =
            "voice_search_movies_page"
        private const val FIREBASE_VOICE_SEARCH_HOME_PAGE =
            "voice_search_home_page"
        private const val FIREBASE_VOICE_SEARCH_SERIALS_PAGE =
            "voice_search_serials_page"
        private const val FIREBASE_CLICK_ON_SEARCH_BOX_SERIALS_PAGE =
            "click_on_search_box_serials_page"
        private const val FIREBASE_CLICK_ON_SEARCH_BOX_HOME_PAGE =
            "click_on_search_box_home_page"
        private const val FIREBASE_CLICK_ON_SEARCH_BOX_MOVIES_PAGE =
            "click_on_search_box_movies_page"
        private const val FIREBASE_CLICK_ON_SERIAL_SERIAL_PAGE =
            "click_on_serial_serial_page"
        private const val FIREBASE_CLICK_ON_SERIAL_SEARCHED_SERIAL =
            "click_on_serial_searched_serial_page"
        private const val FIREBASE_CLICK_ON_SERIAL_SEARCHED_HOME =
            "click_on_serial_searched_home_page"
        private const val FIREBASE_CLICK_ON_MOVIE_SEARCHED_HOME =
            "click_on_movie_searched_home_page"
        private const val FIREBASE_CLICK_ON_SERIAL_HOME =
            "click_on_serial_home_page"
        private const val FIREBASE_CLICK_ON_MOVIE_HOME =
            "click_on_movie_home_page"
        private const val FIREBASE_CLICK_ON_SAVE_PASS_SETTING_PAGE =
            "click_on_save_pass_setting_page"
        private const val FIREBASE_CLICK_ON_SAVE_TIMER_SETTING_PAGE =
            "click_on_save_timer_setting_page"
        private const val FIREBASE_SHOW_FINISH_TIMER_DIALOG = "show_finish_timer_dialog"
        private const val FIREBASE_CLICK_ON_MENU_PROFILE = "click_on_menu_in_profile"
        private const val FIREBASE_CLICK_ON_EXIT_TIMER_DIALOG = "click_on_exit_timer_dialog"
        private const val FIREBASE_CLICK_ON_RENEWAL_TIMER_DIALOG = "click_on_renewal_timer_dialog"
        private const val FIREBASE_CLICK_ON_FORGET_PASSWORD_SETTING_PASSWORD =
            "click_on_forget_password_setting_page"
        private const val FIREBASE_CLICK_ON_EPISODE =
            "click_on_episode"
        private const val FIREBASE_CLICK_ON_MOVIE_MOVIES_PAGE =
            "click_on_movie_movies_page"

        // play video
        private const val FIREBASE_WATCHED_25_PERCENT = "watched_25_percent"
        private const val FIREBASE_WATCHED_50_PERCENT = "watched_50_percent"
        private const val FIREBASE_WATCHED_75_PERCENT = "watched_75_percent"

        //device type
        private const val FIREBASE_USER_DEVICE_TYPE = "user_device_type"

        //challenge
        private const val FIREBASE_CLICK_ON_CHALLENGE = "click_on_challenge"
        private const val FIREBASE_CLICK_ON_CHALLENGE_BANNER = "click_on_challenge_banner"
        private const val FIREBASE_CLICK_ON_ITEM = "click_on_challenge_item"
        private const val FIREBASE_ENTER_THE_CHALLENGE = "enter_the_challenge"
        private const val FIREBASE_CLICK_ON_VIEW_WINNER = "click_on_view_winners"
        private const val FIREBASE_SUBMIT_CHALLENGES = "submit_challenges"
        private const val FIREBASE_CLICK_ON_NEXT_QUESTION = "click_on_next_question"


        // AdTrace
        private const val ADTRACE_OPEN_APP_LOGIN_MODE = "1zl7ea"
        private const val ADTRACE_LOGIN_DEPENDENT_USER = "0yftu2"
        private const val ADTRACE_SIGNUP_DEPENDENT_USER = "ju8n7s"
        private const val ADTRACE_PLAY_VIDEO = "mvc3jq"
        private const val ADTRACE_VIDEO_ERROR = "wv5jz5"
        private const val ADTRACE_VIDEO_END = "yrh0xy"
        private const val ADTRACE_OPEN_COLLECTION = "i2hq9n"
        private const val ADTRACE_OPEN_SEASON = "ax34yv"
        private const val ADTRACE_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE = "v3i9ma"
        private const val ADTRACE_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE = "0jeg8l"
        private const val ADTRACE_CLICK_ON_ABOUT_US = "v6ynv5"
        private const val ADTRACE_CLICK_ON_PRIVACY = "wscec4"
        private const val ADTRACE_CLICK_ON_BANNER = "idgl76"
        private const val ADTRACE_SHOW_PROMOTION_BANNER = ""
        private const val ADTRACE_END_VIDEO_PROMOTION_BANNER = ""
        private const val ADTRACE_CLICK_ON_FAVE = "prx3go"
        private const val ADTRACE_CLICK_ON_SHARE = "a7so2p"
        private const val ADTRACE_CLICK_ON_VIDEO = "l83yub"
        private const val ADTRACE_SELECT_SUBSCRIPTION_TO_BUY = "fst75n"
        private const val ADTRACE_FAILED_PAYMENTS = "cj7ce7"
        private const val ADTRACE_SUCCESSFUL_PAYMENTS = "z4gyzv"
        private const val ADTRACE_CLICK_ON_BUY_SUBSCRIPTION_BUTTON = "8al1fb"
        private const val ADTRACE_SEND_MOBILE_NUMBER = "z9yjx6"
        private const val ADTRACE_SEND_OTP_CODE = "h1ut6c"

        private const val ADTRACE_BUYING_SUBSCRIPTION_IS_SUCCESSFUL = "6s06mi"


        //challenge
        private const val ADTRACE_CLICK_ON_CHALLENGE = "xspfr5"
        private const val ADTRACE_CLICK_ON_CHALLENGE_BANNER = "owcv2h"
        private const val ADTRACE_CLICK_ON_CHALLENGE_ITEM = "9xha8f"
        private const val ADTRACE_ENTER_THE_CHALLENGE = "c5fbqa"
        private const val ADTRACE_CLICK_ON_VIEW_WINNER = "rea2em"
        private const val ADTRACE_SUBMIT_CHALLENGES = "kd32z6"
        private const val ADTRACE_CLICK_ON_NEXT_QUESTION = "34tr1q"
    }


    fun enterProfilePage() {
        Logger.d(ANALYTICS_EVENTS, "click_on_forget_password_setting_page")
        sendFirebaseEvent(FIREBASE_ENTER_PROFILE_PAGE)
    }

    fun clickOnCollectionFreemiumDialog() {
        Logger.d(ANALYTICS_EVENTS, "click_on_collection_freemium_dialog")
        sendFirebaseEvent(FIREBASE_CLICK_ON_COLLECTION_FREEMIUM_DIALOG)
    }


    fun clickOnBuySubFreemiumDialogFilmFinished() {
        Logger.d(ANALYTICS_EVENTS, "click_buy_sub_finish_film_freemium_dlg")
        sendFirebaseEvent(FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_FINISH_FILM_FREEMIUM_DIALOG)
    }

    fun clickOnFilmFreemiumDialog() {
        Logger.d(ANALYTICS_EVENTS, "click_on_film_freemium_dialog")
        sendFirebaseEvent(FIREBASE_CLICK_ON_FILM_FREEMIUM_DIALOG)
    }

    fun clickOnBuySubFreemiumDialogEpisodeFinished() {
        Logger.d(ANALYTICS_EVENTS, "click_buy_sub_finish_ep_freemium_dlg")
        sendFirebaseEvent(FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_FINISH_EPISODE_FREEMIUM_DIALOG)
    }

    fun clickOnForgetPassword() {
        Logger.d(ANALYTICS_EVENTS, "click_on_forget_password_setting_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_FORGET_PASSWORD_SETTING_PASSWORD)

    }

    fun clickOnEpisode(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_episode")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_EPISODE, bundle)

    }

    fun clickOnMovieMoviesPage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_movie_movies_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_MOVIE_MOVIES_PAGE, bundle)

    }

    fun clickOnRenewalTimerDialog() {
        Logger.d(ANALYTICS_EVENTS, "click_on_renewal_timer_dialog")
        sendFirebaseEvent(FIREBASE_CLICK_ON_RENEWAL_TIMER_DIALOG)
    }

    fun clickOnExitTimerDialog() {
        Logger.d(ANALYTICS_EVENTS, "click_on_exit_timer_dialog")
        sendFirebaseEvent(FIREBASE_CLICK_ON_EXIT_TIMER_DIALOG)
    }

    fun showFinishTimerDialog() {
        Logger.d(ANALYTICS_EVENTS, "show_finish_timer_dialog")
        sendFirebaseEvent(FIREBASE_SHOW_FINISH_TIMER_DIALOG)
    }

    fun clickOnMenuProfileEvent() {
        Logger.d(ANALYTICS_EVENTS, "click_on_menu_in_profile")
        sendFirebaseEvent(FIREBASE_CLICK_ON_MENU_PROFILE)
    }

    fun clickOnSaveTimerButton(hour: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_save_timer_setting_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, hour)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SAVE_TIMER_SETTING_PAGE, bundle)
    }

    fun clickOnSavePasswordButton() {
        Logger.d(ANALYTICS_EVENTS, "click_on_save_pass_setting_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_SAVE_PASS_SETTING_PAGE)
    }

    fun clickOnSaveReportButton(reportType: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_save_report_setting_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, reportType)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SAVE_REPORT_SETTING_PAGE, bundle)
    }

    fun clickOnSerialSearchedSerialPageEvent(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_serial_searched_serials_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SERIAL_SEARCHED_SERIAL, bundle)
    }

    fun clickOnSerialSerialsPageEvent(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_serial_serial_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SERIAL_SERIAL_PAGE, bundle)
    }

    fun clickOnSearchBoxSerialsPage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_search_box_serials_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SEARCH_BOX_SERIALS_PAGE, bundle)
    }

    fun clickOnSearchBoxHomePage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_search_box_home_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SEARCH_BOX_HOME_PAGE, bundle)
    }

    fun clickOnSearchBoxMoviesPage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_search_box_movies_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SEARCH_BOX_MOVIES_PAGE, bundle)
    }

    //
    fun voiceSearchSerialsPage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "voice_search_serials_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_VOICE_SEARCH_SERIALS_PAGE, bundle)
    }

    fun voiceSearchHomePage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "voice_search_home_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_VOICE_SEARCH_HOME_PAGE, bundle)
    }

    fun voiceSearchMoviesPage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "voice_search_movies_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_VOICE_SEARCH_MOVIES_PAGE, bundle)
    }

    fun clickOnSerialSearchedHomeEvent(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_serial_searched_home_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SERIAL_SEARCHED_HOME, bundle)
    }

    fun clickOnMovieSearchedHomeEvent(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_movie_searched_home_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_MOVIE_SEARCHED_HOME, bundle)
    }

    fun clickOnSerialHomeEvent(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_serial_home_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SERIAL_HOME, bundle)
    }

    fun clickOnMovieHomeEvent(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_movie_home_page")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_MOVIE_HOME, bundle)
    }

    fun clickOnTimerIcon() {
        Logger.d(ANALYTICS_EVENTS, "click_on_timer_icon_setting_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_TIMER_ICON_SETTING_PAGE)
    }

    fun clickOnSetPasswordIcon() {
        Logger.d(ANALYTICS_EVENTS, "click_on_set_pass_icon_setting_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_SET_PASS_ICON_SETTING_PAGE)
    }

    fun clickOnReportIcon() {
        Logger.d(ANALYTICS_EVENTS, "click_on_report_icon_setting_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_REPORT_ICON_SETTING_PAGE)
    }

    fun correctPasswordCustomSettingPage() {
        Logger.d(ANALYTICS_EVENTS, "correct_pass_custom_setting_page")
        sendFirebaseEvent(FIREBASE_CORRECT_PASS_CUSTOM_SETTING_PAGE)
    }

    fun wrongPasswordCustomSettingPage() {
        Logger.d(ANALYTICS_EVENTS, "wrong_pass_custom_setting_page")
        sendFirebaseEvent(FIREBASE_WRONG_PASS_CUSTOM_SETTING_PAGE)
    }

    fun correctPasswordMultipleSettingPage() {
        Logger.d(ANALYTICS_EVENTS, "correct_pass_multiple_setting_page")
        sendFirebaseEvent(FIREBASE_CORRECT_PASS_MULTIPLE_SETTING_PAGE)
    }

    fun wrongPasswordMultipleSettingPage() {
        Logger.d(ANALYTICS_EVENTS, "wrong_pass_multiple_setting_page")
        sendFirebaseEvent(FIREBASE_WRONG_PASS_MULTIPLE_SETTING_PAGE)
    }

    fun showEnterPasswordDialog(dialogType: String) {
        Logger.d(ANALYTICS_EVENTS, "show_enter_pass_dialog")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, dialogType)
        }
        sendFirebaseEvent(FIREBASE_SHOW_ENTER_PASS_DIALOG, bundle)
    }

    fun clickOnSettingIconProfilePage() {
        Logger.d(ANALYTICS_EVENTS, "click_on_setting_icon_profile_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_SETTING_ICON_PROFILE_PAGE)
    }

    fun clickOnParentSettingIconProfilePage() {
        Logger.d(ANALYTICS_EVENTS, "click_parent_setting_icn_profile_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PARENT_SETTING_ICON_PROFILE_PAGE)
    }

    fun sendDownloadStart(title: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_START, bundle)
    }

    fun sendSuccessOtp() {
        sendFirebaseEvent(FIREBASE_SUCCESS_OTP_EVENT)
    }

    fun sendGetChildren() {
        sendFirebaseEvent(FIREBASE_GET_CHILDREN)
    }

    fun sendDownloadSpeed(speed: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, speed)
        }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_SPEED, bundle)
    }

    fun sendDownloadError(error: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, error)
        }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_ERROR, bundle)
    }

    fun sendDownloadCompleted(name: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_COMPLETE, bundle)
    }

    fun clickOnYesUpdateDialog() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_YES_UPDATE_DIALOG)
    }

    fun clickOnNoUpdateDialog() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_NO_UPDATE_DIALOG)
    }

    fun clickOnRelatedVideo() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_RELATED_VIDEO)
    }

    fun buyingSubscriptionIsSuccessful(name: String?, flavor: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, flavor)
        }
        sendFirebaseEvent(FIREBASE_BUYING_SUBSCRIPTION_IS_SUCCESSFUL, bundle)

        val hashMap = HashMap<String, String>()
        name?.let {
            hashMap[FirebaseAnalytics.Param.ITEM_NAME] = name
        }
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = flavor

        sendAdTraceEvent(ADTRACE_BUYING_SUBSCRIPTION_IS_SUCCESSFUL, hashMap)
    }

    fun buyingSubscriptionIsNotSuccessful(name: String?, flavor: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, flavor)
        }
        sendFirebaseEvent(FIREBASE_BUYING_SUBSCRIPTION_IS_NOT_SUCCESSFUL, bundle)
    }

    fun checkVoucherFailed() {
        sendFirebaseEvent(FIREBASE_CHECK_VOUCHER_FAILED)
    }

    fun checkVoucherSuccessful() {
        sendFirebaseEvent(FIREBASE_CHECK_VOUCHER_SUCCESSFUL)
    }

    fun clickOnVoucherButton() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_VOUCHER_BUTTON)
    }

    fun clickOnYesPremiumTimeDialog() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_YES_PREMIUM_TIME_DIALOG)
    }

    fun clickOnNoPremiumTimeDialog() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_NO_PREMIUM_TIME_DIALOG)
    }

    fun clickOnYesPremiumDownloadDialog() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_YES_PREMIUM_DOWNLOAD_DIALOG)
    }

    fun clickOnNoPremiumDownloadDialog() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_NO_PREMIUM_DOWNLOAD_DIALOG)
    }


    fun clickOnSearchBoxSearchPage(name: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SEARCH_BOX_SINGLE_PAGE, bundle)
    }

    fun sendVoiceSearchKeyWord(name: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_VOICE_SEARCH_KEYWORD, bundle)
    }

    fun clickOnSearchIconHomePage() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_SEARCH_ICON_HOME_PAGE)
    }

    fun endAdsSinglePage(videoHash: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, videoHash) }
        sendFirebaseEvent(FIREBASE_END_ADS_SINGLE_PAGE, bundle)
    }

    fun clickOnAdsLinkSinglePage(link: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, link) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_ADS_LINK_SINGLE_PAGE, bundle)
    }

    fun clickOnSkippAdsSinglePage(videoHash: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, videoHash) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SKIPP_ADS_SINGLE_PAGE, bundle)
    }

    fun clickOnCollectionIconHomePage() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_Collection_ICON_HOME_PAGE)
    }

    fun clickOnFilmIconHomePage() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_FILM_ICON_HOME_PAGE)
    }

    fun clickOnFilmBanner() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_FILM_BANNER)
    }

    fun clickOnPauseDownloadedVideo(name: String, mode: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, mode)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_PAUSE_DOWNLOADING_VIDEO, bundle)
    }

    fun clickOnResumeDownloadedVideo(name: String, mode: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, mode)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_RESUME_DOWNLOADING_VIDEO, bundle)
    }

    fun clickOnRemoveDownloadedVideo(name: String, mode: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, mode)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_REMOVE_DOWNLOADED_VIDEO, bundle)
    }

    fun clickOnPlayDownloadedVideo(name: String, mode: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, name)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, mode)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_PLAY_DOWNLOADED_VIDEO, bundle)
    }

    fun clickOnDownloadIconSinglePage(name: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_DOWNLOAD_ICON_SINGLE_PAGE, bundle)
    }

    fun clickOnTeaserSinglePage(name: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_teaser_single_page")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_TEASER_SINGLE_PAGE, bundle)
    }

    fun autoPlayTeaser(name: String) {
        Logger.d(ANALYTICS_EVENTS, "auto_play_teaser")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_AUTO_PLAY_TEASER, bundle)
    }

    fun enterSinglePage(name: String?) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_ENTER_SINGLE_PAGE, bundle)
    }

    fun clickOnInternalDownloadIconSinglePage(name: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_INTERNAL_DOWNLOAD_ICON_SINGLE_PAGE, bundle)
    }


    fun clickOnSubscriptionPlan(planName: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, planName) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SUBSCRIPTION_PLAN, bundle)
    }

    fun clickOnSeeSubscriptionsList() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_SEE_SUBSCRIPTIONS_LIST)
    }

    fun clickOnPremiumIconHomePage() {
        Logger.d(ANALYTICS_EVENTS, "click_on_premium_icon_home_page")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PREMIUM_ICON_HOME_PAGE)
    }

    fun clickOnDownloadIconHomePage() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_DOWNLOAD_ICON_HOME_PAGE)
    }

    fun clickOnHomeIconNavigation() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_HOME_ICON_NAVIGATION)
    }

    fun clickOnProfileIconHomePage() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_PROFILE_ICON_HOME_PAGE)
    }

    fun homeScreenEndList() {
        sendFirebaseEvent(FIREBASE_HOME_SCREEN_END_LIST)
    }

    fun collectionScreenEndList() {
        sendFirebaseEvent(FIREBASE_COLLECTION_SCREEN_END_LIST)
    }

    fun enterCollectionActivity() {
        sendFirebaseEvent(FIREBASE_ENTER_COLLECTION_ACTIVITY)
        sendAdTraceEvent(FIREBASE_ENTER_COLLECTION_ACTIVITY)
    }

    fun enterCollectionActivityBanner() {
        sendFirebaseEvent(FIREBASE_ENTER_COLLECTION_ACTIVITY_BANNER)
        sendAdTraceEvent(FIREBASE_ENTER_COLLECTION_ACTIVITY_BANNER)
    }

    fun enterCollectionActivityNotBanner() {
        sendFirebaseEvent(FIREBASE_ENTER_COLLECTION_ACTIVITY_NOT_BANNER)
        sendAdTraceEvent(FIREBASE_ENTER_COLLECTION_ACTIVITY_NOT_BANNER)
    }

    fun clickCollectionAgeRangeBannerEvent(ageRange: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, ageRange) }
        sendFirebaseEvent(FIREBASE_COLLECTION_AGE_RANGE_CLICK_BANNER, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = ageRange
        sendAdTraceEvent(FIREBASE_COLLECTION_AGE_RANGE_CLICK_BANNER, hashMap)
    }

    fun clickMovieAgeRangeEvent(ageRange: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, ageRange) }
        sendFirebaseEvent(FIREBASE_MOVIE_AGE_RANGE_CLICK, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = ageRange
        sendAdTraceEvent(FIREBASE_MOVIE_AGE_RANGE_CLICK, hashMap)
    }

    fun clickCollectionAgeRangeNotBannerEvent(ageRange: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, ageRange) }
        sendFirebaseEvent(FIREBASE_COLLECTION_AGE_RANGE_CLICK_NOT_BANNER, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = ageRange
        sendAdTraceEvent(FIREBASE_COLLECTION_AGE_RANGE_CLICK_NOT_BANNER, hashMap)
    }

    fun paymentIsNotSuccessful() {
        sendFirebaseEvent(FIREBASE_SUBSCRIPTION_IS_NOT_SUCCESSFUL)
        sendAdTraceEvent(FIREBASE_SUBSCRIPTION_IS_NOT_SUCCESSFUL)
    }

    fun sendIsBoughtSubscription() {
        sendFirebaseEvent(FIREBASE_SUBSCRIPTION_IS_BOUGHT)
        sendAdTraceEvent(FIREBASE_SUBSCRIPTION_IS_BOUGHT)
    }

    fun enterSearchActivity() {
        sendFirebaseEvent(FIREBASE_ENTER_SEARCH_ACTIVITY)
    }

    fun enterFavouriteActivity() {
        sendFirebaseEvent(FIREBASE_ENTER_FAVOURITE_ACTIVITY)
    }

    fun loginAsDependentUser() {
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        sendAdTraceEvent(ADTRACE_LOGIN_DEPENDENT_USER)
    }

    fun signupAsDependentUser() {
        sendFirebaseEvent(FIREBASE_SIGNUP_DEPENDENT_USER)
        sendAdTraceEvent(ADTRACE_SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_ABOUT_US)
        sendAdTraceEvent(ADTRACE_CLICK_ON_ABOUT_US)
    }

    fun clickOnAboutUsOnPrivacy() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_PRIVACY)
        sendAdTraceEvent(ADTRACE_CLICK_ON_PRIVACY)
    }

    fun clickOnBannerEvent() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_BANNER)
        sendAdTraceEvent(ADTRACE_CLICK_ON_BANNER)
    }

    fun showPromotionBannerEvent() {
        sendFirebaseEvent(FIREBASE_SHOW_PROMOTION_BANNER)
        sendAdTraceEvent(ADTRACE_SHOW_PROMOTION_BANNER)
    }

    fun endPromotionVideoBannerEvent() {
        sendFirebaseEvent(FIREBASE_END_VIDEO_PROMOTION_BANNER)
        sendAdTraceEvent(ADTRACE_END_VIDEO_PROMOTION_BANNER)
    }

    fun playVideoEvent(title: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_PLAY_VIDEO, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(ADTRACE_PLAY_VIDEO, hashMap)
    }

    fun clickOnPlayButtonEvent(title: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_PLAY_VIDEO_BUTTON, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(FIREBASE_CLICK_ON_PLAY_VIDEO_BUTTON, hashMap)
    }


    fun videoErrorEvent() {
        sendFirebaseEvent(FIREBASE_VIDEO_ERROR)
        sendAdTraceEvent(ADTRACE_VIDEO_ERROR)
    }

    fun videoEndEvent() {
        sendFirebaseEvent(FIREBASE_VIDEO_END)
        sendAdTraceEvent(ADTRACE_VIDEO_END)
    }

    fun openCollectionEvent(title: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_OPEN_COLLECTION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(ADTRACE_OPEN_COLLECTION, hashMap)
    }

    fun clickOnSeasonDetail(title: String) {
        Logger.d(ANALYTICS_EVENTS, "click_on_season_detail")

        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SEASON_DETAIL, bundle)
    }

    fun openSeasonEvent(title: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_OPEN_SEASON, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(ADTRACE_OPEN_SEASON, hashMap)
    }


    fun openSubscriptionFromProfilePage() {
        sendFirebaseEvent(FIREBASE_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE)
        sendAdTraceEvent(ADTRACE_OPEN_SUBSCRIPTION_FROM_PROFILE_PAGE)
    }

    fun openSubscriptionFromSinglePage() {
        sendFirebaseEvent(FIREBASE_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE)
        sendAdTraceEvent(ADTRACE_OPEN_SUBSCRIPTION_FROM_SINGLE_PAGE)
    }

    fun openAppLoginMode() {
        sendFirebaseEvent(FIREBASE_OPEN_APP_LOGIN_MODE)
        sendAdTraceEvent(ADTRACE_OPEN_APP_LOGIN_MODE)
    }

    fun clickOnFave(title: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_FAVE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(ADTRACE_CLICK_ON_FAVE, hashMap)
    }

    fun clickOnShare(title: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SHARE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(ADTRACE_CLICK_ON_SHARE, hashMap)
    }

    fun clickOnVideo(title: String, type: ProductType) {
        val videoType = if (type == ProductType.Film) "film" else "episode"

        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putString(FirebaseAnalytics.Param.ITEM_ID, videoType)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_VIDEO, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(ADTRACE_CLICK_ON_VIDEO, hashMap)
    }


    fun clickOnVideoSearchPage(title: String, type: ProductType) {
        val videoType = if (type == ProductType.Film) "film" else "episode"

        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putString(FirebaseAnalytics.Param.ITEM_ID, videoType)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_VIDEO_SEARCH_PAGE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(ADTRACE_CLICK_ON_VIDEO, hashMap)
    }

    fun selectSubscriptionToBuy() {
        sendFirebaseEvent(FIREBASE_SELECT_SUBSCRIPTION_TO_BUY)
        sendAdTraceEvent(ADTRACE_SELECT_SUBSCRIPTION_TO_BUY)
    }

    fun failedPayments() {
        sendFirebaseEvent(FIREBASE_FAILED_PAYMENTS)
        sendAdTraceEvent(ADTRACE_FAILED_PAYMENTS)
    }

    fun successfulPayments() {
        sendFirebaseEvent(FIREBASE_SUCCESSFUL_PAYMENTS)
        sendAdTraceEvent(ADTRACE_SUCCESSFUL_PAYMENTS)
    }

    fun clickOnBuySubscriptionButton() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_BUY_SUBSCRIPTION_BUTTON)
        sendAdTraceEvent(ADTRACE_CLICK_ON_BUY_SUBSCRIPTION_BUTTON)
    }

    fun sendMobileNumber() {
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
        sendAdTraceEvent(ADTRACE_SEND_MOBILE_NUMBER)
    }

    fun loginAsAdult() {
        Logger.d(ANALYTICS_EVENTS, FIREBASE_LOGIN_AS_ADULT)
        sendFirebaseEvent(FIREBASE_LOGIN_AS_ADULT)
    }

    fun loginAsOnlyChild() {
        Logger.d(ANALYTICS_EVENTS, FIREBASE_LOGIN_AS_ONLY_CHILD)
        sendFirebaseEvent(FIREBASE_LOGIN_AS_ONLY_CHILD)
    }

    fun selectFromChildren() {
        Logger.d(ANALYTICS_EVENTS, FIREBASE_SELECT_FROM_CHILDREN)
        sendFirebaseEvent(FIREBASE_SELECT_FROM_CHILDREN)
    }

    fun clickOnSwitchAccount() {
        Logger.d(ANALYTICS_EVENTS, FIREBASE_CLICK_ON_SWITCH_ACCOUNT)
        sendFirebaseEvent(FIREBASE_CLICK_ON_SWITCH_ACCOUNT)
    }

    fun childSwitchedSuccessful() {
        Logger.d(ANALYTICS_EVENTS, FIREBASE_CHILD_SWITCHED_SUCCESSFUL)
        sendFirebaseEvent(FIREBASE_CHILD_SWITCHED_SUCCESSFUL)
    }

    fun sendOtpCode() {
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE)
        sendAdTraceEvent(ADTRACE_SEND_OTP_CODE)
    }

    fun enterCharacterDataActivity(characterName: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, characterName) }
        sendFirebaseEvent(FIREBASE_ENTER_CHARACTER_DATA_ACTIVITY, bundle)
    }

    fun charactersListEndList() {
        sendFirebaseEvent(FIREBASE_CHARACTERS_LIST_END_LIST)
    }

    fun clickOnHomeBannerEvent(parameter: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, parameter) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_HOME_BANNER, bundle)
    }

    fun scrolledToEndHomeEndList() {
        sendFirebaseEvent(FIREBASE_SCROLLED_TO_END_HOME_BANNER_LIST)
    }


    fun percent25IsWatched(title: String) {
        Logger.d(ANALYTICS_EVENTS, "watched_25_percent , title is : $title")
        sendFirebaseEvent(FIREBASE_WATCHED_25_PERCENT)
    }

    fun percent50IsWatched(title: String) {
        Logger.d(ANALYTICS_EVENTS, "watched_50_percent , title is : $title")
        sendFirebaseEvent(FIREBASE_WATCHED_50_PERCENT)
    }

    fun percent75IsWatched(title: String) {
        Logger.d(ANALYTICS_EVENTS, "watched_75_percent , title is : $title")
        sendFirebaseEvent(FIREBASE_WATCHED_75_PERCENT)
    }

    fun enterPurchaseHistoryPage() {
        Logger.d(ANALYTICS_EVENTS, FIREBASE_ENTER_PURCHASE_HISTORY)
        sendFirebaseEvent(FIREBASE_ENTER_PURCHASE_HISTORY)
    }

    fun sendDeviceTypeEvent(name: String) {
        Logger.d(ANALYTICS_EVENTS, FIREBASE_USER_DEVICE_TYPE)
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, name) }
        sendFirebaseEvent(FIREBASE_USER_DEVICE_TYPE, bundle)
    }


    /**
     * Challenges
     */

    fun clickOnChallengeTabEvent() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_CHALLENGE)
        sendAdTraceEvent(ADTRACE_CLICK_ON_CHALLENGE)
    }

    fun clickOnChallengeViewWinnerEvent() {
        sendFirebaseEvent(FIREBASE_CLICK_ON_VIEW_WINNER)
        sendAdTraceEvent(ADTRACE_CLICK_ON_VIEW_WINNER)
    }

    fun clickOnChallengeBannerEvent(bannerId: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_ID, bannerId) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_CHALLENGE_BANNER, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = bannerId
        sendAdTraceEvent(ADTRACE_CLICK_ON_CHALLENGE_BANNER, hashMap)
    }

    fun clickOnChallengeItemEvent(challengeId: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_ID, challengeId) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_ITEM, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = challengeId
        sendAdTraceEvent(ADTRACE_CLICK_ON_CHALLENGE_ITEM, hashMap)
    }

    fun clickOnEnterTheChallengeEvent(challengeId: String) {
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_ID, challengeId) }
        sendFirebaseEvent(FIREBASE_ENTER_THE_CHALLENGE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = challengeId
        sendAdTraceEvent(ADTRACE_ENTER_THE_CHALLENGE, hashMap)
    }

    fun clickOnSubmitChallengeQuestionEvent(challengeId: String, state: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, state)
            putString(FirebaseAnalytics.Param.ITEM_ID, challengeId)
        }
        sendFirebaseEvent(FIREBASE_SUBMIT_CHALLENGES, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = challengeId
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = state
        sendAdTraceEvent(ADTRACE_SUBMIT_CHALLENGES, hashMap)
    }

    fun clickOnNextChallengeQuestionEvent(questionNumber: String, challengeName: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, challengeName)
            putString(FirebaseAnalytics.Param.ITEM_ID, questionNumber)
        }

        sendFirebaseEvent(FIREBASE_CLICK_ON_NEXT_QUESTION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = questionNumber
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = challengeName
        sendAdTraceEvent(ADTRACE_CLICK_ON_NEXT_QUESTION, hashMap)
    }


    /**
     * Send Events
     */
    private fun sendAdTraceEvent(key: String, hashMap: HashMap<String, String>? = null) {
        if (!BuildConfig.DEBUG) {
            val adTraceEvent = AdTraceEvent(key)
            hashMap?.forEach { map ->
                adTraceEvent.addEventParameter(map.key, map.value)
            }
            AdTrace.trackEvent(adTraceEvent)
        }
    }

    private fun sendFirebaseEvent(key: String, bundle: Bundle? = null) {
        if (!BuildConfig.DEBUG) {
            firebaseAnalytics.logEvent(key, bundle)
        }
    }

    fun sendScreenViewEvent(screenName: String?) {
        Logger.d(ANALYTICS_EVENTS, " :sendScreenViewEvent() , screenName = $screenName")
        if (!BuildConfig.DEBUG) {
            val bundle = Bundle()
            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        }
    }

}