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

        //play story
        private const val FIREBASE_PLAY_STORY = "play_story"
        private const val FIREBASE_PLAYER_WENT_BACKGROUND = "player_went_background"
        private const val FIREBASE_OPEN_STORY_BY_STATION = "open_story_by_station"
        private const val FIREBASE_PLAY_STORY_BY_STATION = "play_story_by_station"
        private const val FIREBASE_OPEN_PLAYER_BY_NOTIFICATION = "open_player_by_notification"
        private const val FIREBASE_OPEN_SUBMITTED_STORY = "open_submitted_story"
        private const val FIREBASE_PLAY_SUBMITTED_STORY = "play_submitted_story"

        private const val FIREBASE_PLAY_STORY_ERROR = "play_story_error"
        private const val FIREBASE_PLAY_STORY_SCREEN_TIME = "play_story_screen_time"
        private const val FIREBASE_OPEN_LIST_PAGE = "open_list_page"
        private const val FIREBASE_OPEN_NEWS_PAGE = "open_news_page"
        private const val FIREBASE_BANNER_CLICKED = "banner_clicked"
        private const val FIREBASE_OPEN_LIST_PAGE_ERROR = "open_list_page_error"
        private const val FIREBASE_OPEN_HOME_PAGE_ERROR = "open_home_page_error"
        private const val FIREBASE_REGISTER_STORY_ERROR = "register_story_error"
        private const val FIREBASE_OPEN_HOME_PAGE_SCREEN_TIME = "open_home_page_screen_time"
        private const val FIREBASE_LOGIN_DEPENDENT_USER = "login_dependent_user"
        private const val FIREBASE_LOGIN_REASON_DISMISSED = "login_reason_dismissed"
        private const val FIREBASE_LOGIN_REASON_REGISTER_CLICKED = "login_reason_register_clicked"
        private const val FIREBASE_LOGIN_REASON_OPEN = "login_reason_open"
        private const val FIREBASE_LOGIN_ERROR = "login_error"
        private const val FIREBASE_SIGN_UP_ERROR = "sign_up_error"
        private const val FIREBASE_SIGNUP_DEPENDENT_USER = "signup_dependent_user"
        private const val FIREBASE_LOGIN_AS_ADULT = "login_as_adult"
        private const val FIREBASE_LOGIN_AS_ONLY_CHILD = "login_as_only_child"
        private const val FIREBASE_SELECT_FROM_CHILDREN = "select_from_children"
        private const val FIREBASE_CLICK_ON_SWITCH_ACCOUNT = "click_on_switch_account"
        private const val FIREBASE_CHILD_SWITCHED_SUCCESSFUL = "child_switch_successful"
        private const val FIREBASE_CLICK_ON_SHARE = "click_on_share_button"
        private const val FIREBASE_CLICK_ON_ABOUT_US = "click_on_about_us_button"
        private const val FIREBASE_CLICK_ON_PRIVACY = "click_on_privacy_policy_button"
        private const val FIREBASE_SEND_MOBILE_NUMBER = "send_mobile_number"
        private const val FIREBASE_SELECT_CHILD_TO_LOGIN = "select_child_to_login"
        private const val FIREBASE_SEND_USER_INFO = "send_user_info"
        private const val FIREBASE_SEND_OTP_CODE = "send_OTP_code"
        private const val FIREBASE_GET_TOKEN = "get_token"
        private const val FIREBASE_LOG_OUT = "log_out"
        private const val FIREBASE_EMPTY_NAME_ERROR = "empty_name_error"
        private const val FIREBASE_EMPTY_AGE_ERROR = "empty_age_error"
        private const val FIREBASE_REGISTERED_CHILD_AGE = "registered_child_age"
        private const val FIREBASE_MORE_THAN_TWO_CHILDREN_LIMIT = "more_than_two_children_limit"
        private const val FIREBASE_EMPTY_OTP_CODE_ERROR = "empty_otp_code_error"
        private const val FIREBASE_ENTER_COMPLETE_OTP_CODE_ERROR = "enter_complete_otp_code_error"
        private const val FIREBASE_WRONG_OR_EXPIRED_OTP_CODE_ERROR =
            "wrong_or_expired_otp_code_error"
        private const val FIREBASE_SEND_OTP_CODE_AGAIN = "send_otp_code_again"
        private const val FIREBASE_CONFIRM_OTP_CODE = "confirm_otp_code"
        private const val FIREBASE_MOBILE_NUMBER_ERROR = "mobile_number_error"
        private const val FIREBASE_BACK_PRESSED_ON_MOBIL_ENTRY_PAGE =
            "back_pressed_on_mobil_entry_page"

        private const val FIREBASE_STORY_ENDED = "story_ended"

        private const val FIREBASE_OPEN_SEARCH_PAGE = "open_search_page"
        private const val FIREBASE_CLICK_ON_VOICE_SEARCH = "click_on_voice_search"
        private const val FIREBASE_SEARCH_STORY = "search_story"
        private const val FIREBASE_SEARCH_FROM_CATEGORY = "search_from_category"
        private const val FIREBASE_SEARCH_FROM_HOME_PAGE = "search_from_home_page"
        private const val FIREBASE_SEARCH_FROM_NEWS_PAGE = "search_from_news_page"
        private const val FIREBASE_SEARCH_STORY_ERROR = "search_story_error"
        private const val FIREBASE_SEARCH_STORY_RESULT = "search_story_result"
        private const val FIREBASE_SEARCH_STORY_RESULT_BY_ZERO_VALUE =
            "search_story_result_by_zero_value"

        private const val FIREBASE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON =
            "click_on_mute_un_mute_button"
        private const val FIREBASE_ADD_FAVORITE_STORY = "add_favorite_story"
        private const val FIREBASE_REMOVE_FAVORITE_STORY = "remove_favorite_story"

        private const val FIREBASE_OPEN_FAVE_PAGE = "open_fave_page"
        private const val FIREBASE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE =
            "open_login_from_click_on_fave_page"
        private const val FIREBASE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY =
            "guest_open_login_page_from_story"
        private const val FIREBASE_OPEN_STORY_AS_GUEST = "open_story_as_guest"
        private const val FIREBASE_GUEST_WANT_MORE_FREE_STORY = "guest_want_more_free_story"
        private const val FIREBASE_SELECT_CATEGORY = "select_category"
        private const val FIREBASE_SELECT_SUB_CATEGORY = "select_sub_category"
        private const val FIREBASE_ARRIVE_END_OF_STORIES_LIST = "arrive_end_of_stories_list"
        private const val FIREBASE_OPEN_DOWNLOAD_PAGE = "open_download_page"
        private const val FIREBASE_START_DOWNLOAD = "start_download"
        private const val FIREBASE_DELETE_DOWNLOAD = "delete_download"
        private const val FIREBASE_PAUSE_DOWNLOAD = "pause_download"
        private const val FIREBASE_RESUME_DOWNLOAD = "resume_download"
        private const val FIREBASE_DOWNLOAD_DONE = "download_done"
        private const val FIREBASE_DOWNLOAD_ERROR = "download_error"
        private const val FIREBASE_FREE_DOWNLOAD_LIMIT_REACHED = "free_download_limit_reached"
        private const val FIREBASE_STORY_SLIDER_CHANGED_BY_USER = "story_slider_changed_by_user"

        private const val FIREBASE_FROM_ENTER_TO_FIRST_PLAY_DURATION =
            "from_enter_to_first_play_duration"
        private const val FIREBASE_USER_REGISTER_DURATION = "user_register_duration"
        private const val FIREBASE_STORY_REGISTER_DURATION = "story_register_duration"
        private const val FIREBASE_STORY_PREPARATION_DURATION = "story_preparation_duration"
        private const val FIREBASE_DOWNLOAD_STORY_DURATION = "download_story_duration"
        private const val FIREBASE_SHOW_STORY_TEXT = "show_story_text"
        private const val FIREBASE_SHOW_STORY_INFO = "show_story_info"
        private const val FIREBASE_CHANGE_NIGHT_MODE = "change_night_mode"
        private const val FIREBASE_RATE_STORY = "rate_story"


        // Ad trace

        private const val AD_TRACE_PLAY_STORY = "vr5xad"
        private const val AD_TRACE_PLAYER_WENT_BACKGROUND = "ulh5jl"
        private const val AD_TRACE_OPEN_STORY_BY_STATION = "d53u6c"
        private const val AD_TRACE_PLAY_STORY_BY_STATION = "uzx6fy"
        private const val AD_TRACE_OPEN_PLAYER_BY_NOTIFICATION = "r0xiho"
        private const val AD_TRACE_OPEN_SUBMITTED_STORY = "ars9ze"
        private const val AD_TRACE_PLAY_SUBMITTED_STORY = "utc8lg"


        private const val AD_TRACE_PLAY_STORY_ERROR = "t1cagw"
        private const val AD_TRACE_PLAY_STORY_SCREEN_TIME = "5t2oyf"
        private const val AD_TRACE_REGISTER_STORY_ERROR = "y2qxfi"
        private const val AD_TRACE_OPEN_LIST_PAGE = "66qjgg"
        private const val AD_TRACE_OPEN_NEWS_PAGE = "cq25cr"
        private const val AD_TRACE_FIREBASE_BANNER_CLICKED = "54bw32"
        private const val AD_TRACE_OPEN_LIST_PAGE_ERROR = "p1dovd"
        private const val AD_TRACE_OPEN_HOME_PAGE_ERROR = "htr93s"
        private const val AD_TRACE_OPEN_HOME_PAGE_SCREEN_TIME = "y9pl1z"
        private const val AD_TRACE_LOGIN_DEPENDENT_USER = "ffop7u"
        private const val AD_TRACE_LOGIN_REASON_DISMISSED = "v6y2g2"
        private const val AD_TRACE_LOGIN_REASON_REGISTER_CLICKED = "1lnpog"
        private const val AD_TRACE_LOGIN_REASON_OPEN = "8guku3"
        private const val AD_TRACE_LOGIN_ERROR = "hnb16h"
        private const val AD_TRACE_SIGN_UP_ERROR = "njl8v2"
        private const val AD_TRACE_SIGNUP_DEPENDENT_USER = "7lhqol"
        private const val AD_TRACE_CLICK_ON_SHARE = "ic82oj"
        private const val AD_TRACE_CLICK_ON_ABOUT_US = "rwl0gj"
        private const val AD_TRACE_CLICK_ON_PRIVACY = "bedg0i"
        private const val AD_TRACE_SEND_MOBILE_NUMBER = "q8u54h"
        private const val AD_TRACE_SELECT_CHILD_TO_LOGIN = "lo1ytv"
        private const val AD_TRACE_SEND_USER_INFO = "d1k0ev"
        private const val AD_TRACE_SEND_OTP_CODE = "2mcw10"
        private const val AD_TRACE_GET_TOKEN = "y7cy56"
        private const val AD_TRACE_EMPTY_NAME_ERROR = "wqzy7s"
        private const val AD_TRACE_EMPTY_AGE_ERROR = "meop6g"
        private const val AD_TRACE_REGISTERED_CHILD_AGE = "mm7wwu"
        private const val AD_TRACE_MORE_THAN_TWO_CHILDREN_LIMIT = "mxh8hp"
        private const val AD_TRACE_LOG_OUT = "ipq26s"
        private const val AD_TRACE_EMPTY_OTP_CODE_ERROR = "jrns27"
        private const val AD_TRACE_ENTER_COMPLETE_OTP_CODE_ERROR = "jpiq72"
        private const val AD_TRACE_WRONG_OR_EXPIRED_OTP_CODE_ERROR = "yfpc85"
        private const val AD_TRACE_SEND_OTP_CODE_AGAIN = "u0wz4x"
        private const val AD_TRACE_CONFIRM_OTP_CODE = ""
        private const val AD_TRACE_MOBILE_NUMBER_ERROR = ""
        private const val AD_TRACE_BACK_PRESSED_ON_MOBIL_ENTRY_PAGE = "xy4t5v"

        private const val AD_TRACE_OPEN_SEARCH_PAGE = "skh3kz"
        private const val AD_TRACE_CLICK_ON_VOICE_SEARCH = "s1i51z"
        private const val AD_TRACE_SEARCH_STORY = "o60kr2"
        private const val AD_TRACE_SEARCH_STORY_ERROR = "z1i0uw"
        private const val AD_TRACE_SEARCH_STORY_RESULT = "s4dbsp"
        private const val AD_TRACE_SEARCH_STORY_RESULT_BY_ZERO_VALUE = "dg7rxj"
        private const val AD_TRACE_SEARCH_FROM_CATEGORY = "q6exj4"
        private const val AD_TRACE_SEARCH_FROM_HOME_PAGE = "99y85b"
        private const val AD_TRACE_SEARCH_FROM_NEWS_PAGE = "258owi"

        private const val AD_TRACE_STORY_ENDED = "x3rwfm"
        private const val AD_TRACE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON = "sizoc3"
        private const val AD_TRACE_ADD_FAVORITE_STORY = "nc1vos"
        private const val AD_TRACE_REMOVE_FAVORITE_STORY = "8gyukw"
        private const val AD_TRACE_OPEN_FAVE_PAGE = "nr8ufd"
        private const val AD_TRACE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE = "qjd3ag"
        private const val AD_TRACE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY = "krb787"
        private const val AD_TRACE_OPEN_STORY_AS_GUEST = "lt3rll"
        private const val AD_TRACE_GUEST_WANT_MORE_FREE_STORY = "jmq1u3"
        private const val AD_TRACE_SELECT_CATEGORY = "bd01lq"
        private const val AD_TRACE_SELECT_SUB_CATEGORY = "x3m46s"
        private const val AD_TRACE_ARRIVE_END_OF_STORIES_LIST = "k7upm1"

        private const val AD_TRACE_OPEN_DOWNLOAD_PAGE = "6ctqqf"
        private const val AD_TRACE_START_DOWNLOAD = "suhr99"
        private const val AD_TRACE_DELETE_DOWNLOADED_STORY = "0for0g"
        private const val AD_TRACE_PAUSE_DOWNLOADED_STORY = "iem85g"
        private const val AD_TRACE_RESUME_DOWNLOADED_STORY = "95m0bz"
        private const val AD_TRACE_DOWNLOAD_DONE = "6tl0j2"
        private const val AD_TRACE_DOWNLOAD_ERROR = "lbj9l8"
        private const val AD_TRACE_FREE_DOWNLOAD_LIMIT_REACHED = "bkjw0u"
        private const val AD_TRACE_STORY_SLIDER_CHANGED_BY_USER = "nqlk0c"


        private const val AD_TRACE_FROM_ENTER_TO_FIRST_PLAY_DURATION = "3qwc8c"
        private const val AD_TRACE_USER_REGISTER_DURATION = "4iesof"
        private const val AD_TRACE_STORY_REGISTER_DURATION = "bb3fdi"
        private const val AD_TRACE_STORY_PREPARATION_DURATION = "wilk6l"
        private const val AD_TRACE_DOWNLOAD_STORY_DURATION = "9gfcpe"
        private const val AD_TRACE_SHOW_STORY_TEXT = "wf1682"
        private const val AD_TRACE_SHOW_STORY_INFO = "292b7x"
        private const val AD_TRACE_CHANGE_NIGHT_MODE = "krfcr3"
        private const val AD_TRACE_RATE_STORY = "kc02o6"


    }

    private var sessions: Set<Pair<String, Long>> = setOf()

    private fun startSession(eventKey: String) {
        sessions = sessions.plus(eventKey to System.currentTimeMillis())
    }

    private fun getSession(eventKey: String): Long? {
        return sessions.firstOrNull { it.first == eventKey }?.let {
            sessions = sessions.minus(it)
            it.second
        } ?: kotlin.run {
            Logger.d(ANALYTICS_EVENTS, "Event $eventKey is not started! Call startSession first.")
            null
        }
    }

    fun loginReasonOpen() {
        Logger.d(ANALYTICS_EVENTS, " :loginReasonOpen()")
        sendFirebaseEvent(FIREBASE_LOGIN_REASON_OPEN)
        sendAdTraceEvent(AD_TRACE_LOGIN_REASON_OPEN)
    }

    fun sendScreenViewEvent(screenName: String) {
        Logger.d(ANALYTICS_EVENTS, " :sendScreenViewEvent() , screenName = $screenName")
        if (!BuildConfig.DEBUG) {
            val bundle = Bundle()
            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        }
    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        sendAdTraceEvent(AD_TRACE_LOGIN_DEPENDENT_USER)
    }

    fun loginAsAdult() {
        Logger.d(
            ANALYTICS_EVENTS,
            FIREBASE_LOGIN_AS_ADULT
        )
        sendFirebaseEvent(FIREBASE_LOGIN_AS_ADULT)
    }

    fun loginAsOnlyChild() {
        Logger.d(
            ANALYTICS_EVENTS,
            FIREBASE_LOGIN_AS_ONLY_CHILD
        )
        sendFirebaseEvent(FIREBASE_LOGIN_AS_ONLY_CHILD)
    }

    fun selectFromChildren() {
        Logger.d(
            ANALYTICS_EVENTS,
            FIREBASE_SELECT_FROM_CHILDREN
        )
        sendFirebaseEvent(FIREBASE_SELECT_FROM_CHILDREN)
    }

    fun clickOnSwitchAccount() {
        Logger.d(
            ANALYTICS_EVENTS,
            FIREBASE_CLICK_ON_SWITCH_ACCOUNT
        )
        sendFirebaseEvent(Companion.FIREBASE_CLICK_ON_SWITCH_ACCOUNT)
    }

    fun childSwitchedSuccessful() {
        Logger.d(
            Companion.ANALYTICS_EVENTS,
            Companion.FIREBASE_CHILD_SWITCHED_SUCCESSFUL
        )
        sendFirebaseEvent(FIREBASE_CHILD_SWITCHED_SUCCESSFUL)
    }

    fun loginReasonDismissed(remainingFreeStory: Int, entityId: Long, title: String) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :loginReasonDismissed(), remainingFreeStory :$remainingFreeStory , title :$title"
        )
        val bundle = Bundle().apply {
            putInt(FirebaseAnalytics.Param.NUMBER_OF_ROOMS, remainingFreeStory)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_LOGIN_REASON_DISMISSED, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.NUMBER_OF_ROOMS] = remainingFreeStory.toString()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_LOGIN_REASON_DISMISSED, hashMap)
    }

    fun loginReasonRegisterClicked(remainingFreeStory: Int, entityId: Long, title: String) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :loginButtonClicked(), remainingFreeStory :$remainingFreeStory, title :$title"
        )
        val bundle = Bundle().apply {
            putInt(FirebaseAnalytics.Param.NUMBER_OF_ROOMS, remainingFreeStory)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_LOGIN_REASON_REGISTER_CLICKED, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.NUMBER_OF_ROOMS] = remainingFreeStory.toString()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_LOGIN_REASON_REGISTER_CLICKED, hashMap)
    }

    fun mobileNumberError(errorType: String) {
        Logger.d(ANALYTICS_EVENTS, " :mobileNumberError() , error type : $errorType")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, errorType)
        }
        sendFirebaseEvent(FIREBASE_MOBILE_NUMBER_ERROR, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = errorType
        sendAdTraceEvent(AD_TRACE_MOBILE_NUMBER_ERROR, hashMap)
    }

    fun backPressedOnMobileEntryPage() {
        Logger.d(ANALYTICS_EVENTS, " :backPressedOnMobileEntryPage()")
        sendFirebaseEvent(FIREBASE_BACK_PRESSED_ON_MOBIL_ENTRY_PAGE)
        sendAdTraceEvent(AD_TRACE_BACK_PRESSED_ON_MOBIL_ENTRY_PAGE)
    }

    fun emptyOTPCodeError() {
        Logger.d(ANALYTICS_EVENTS, " :emptyOTPCodeError()")
        sendFirebaseEvent(FIREBASE_EMPTY_OTP_CODE_ERROR)
        sendAdTraceEvent(AD_TRACE_EMPTY_OTP_CODE_ERROR)
    }

    fun enterCompleteOTPCodeError() {
        Logger.d(ANALYTICS_EVENTS, " :enterCompleteOTPCodeError()")
        sendFirebaseEvent(FIREBASE_ENTER_COMPLETE_OTP_CODE_ERROR)
        sendAdTraceEvent(AD_TRACE_ENTER_COMPLETE_OTP_CODE_ERROR)
    }

    fun wrongOrExpiredOTPCodeError() {
        Logger.d(ANALYTICS_EVENTS, " :wrongOrExpiredOTPCodeError()")
        sendFirebaseEvent(FIREBASE_WRONG_OR_EXPIRED_OTP_CODE_ERROR)
        sendAdTraceEvent(AD_TRACE_WRONG_OR_EXPIRED_OTP_CODE_ERROR)
    }

    fun userLoginError() {
        Logger.d(ANALYTICS_EVENTS, " :loginError()")
        sendFirebaseEvent(FIREBASE_LOGIN_ERROR)
        sendAdTraceEvent(AD_TRACE_LOGIN_ERROR)
    }

    fun userSignUpError() {
        Logger.d(ANALYTICS_EVENTS, " :userSignUpError()")
        sendFirebaseEvent(FIREBASE_SIGN_UP_ERROR)
        sendAdTraceEvent(AD_TRACE_SIGN_UP_ERROR)
    }

    fun sendOTPCodeAgain() {
        Logger.d(ANALYTICS_EVENTS, " :sendOTPCodeAgain()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE_AGAIN)
        sendAdTraceEvent(AD_TRACE_SEND_OTP_CODE_AGAIN)
    }

    fun confirmOTPCode() {
        Logger.d(ANALYTICS_EVENTS, " :confirmOTPCode()")
        sendFirebaseEvent(FIREBASE_CONFIRM_OTP_CODE)
        sendAdTraceEvent(AD_TRACE_CONFIRM_OTP_CODE)
    }

    fun searchFromCategory() {
        Logger.d(ANALYTICS_EVENTS, " :searchFromCategory()")
        sendFirebaseEvent(FIREBASE_SEARCH_FROM_CATEGORY)
        sendAdTraceEvent(AD_TRACE_SEARCH_FROM_CATEGORY)
    }

    fun searchFromHomePage() {
        Logger.d(ANALYTICS_EVENTS, " :searchFromHomePage()")
        sendFirebaseEvent(FIREBASE_SEARCH_FROM_HOME_PAGE)
        sendAdTraceEvent(AD_TRACE_SEARCH_FROM_HOME_PAGE)
    }

    fun searchFromNewsPage() {
        Logger.d(ANALYTICS_EVENTS, " :searchFromNewsPage()")
        sendFirebaseEvent(FIREBASE_SEARCH_FROM_NEWS_PAGE)
        sendAdTraceEvent(AD_TRACE_SEARCH_FROM_NEWS_PAGE)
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

    fun clickOnPrivacyPolicy() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnPrivacyPolicy()")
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

    fun openSubmittedStoryEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openSubmittedStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_SUBMITTED_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(AD_TRACE_OPEN_SUBMITTED_STORY, hashMap)
    }

    fun playSubmittedStoryEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playSubmittedStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_SUBMITTED_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(AD_TRACE_PLAY_SUBMITTED_STORY, hashMap)
    }

    fun openStoryByStationEvent(title: String, stationType: StoryStationType) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :openStoryByStationEvent(), title: String :$title: String, stationType: $stationType"
        )
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, stationType.storyStationType)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_BY_STATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = stationType.storyStationType
        sendAdTraceEvent(AD_TRACE_OPEN_STORY_BY_STATION, hashMap)
    }

    fun playStoryByStationEvent(title: String, stationType: StoryStationType) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :playStoryByStationEvent(), title: String :$title: String, stationType: $stationType"
        )
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, stationType.storyStationType)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY_BY_STATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = stationType.storyStationType
        sendAdTraceEvent(AD_TRACE_PLAY_STORY_BY_STATION, hashMap)
    }

    fun openPlayerByNotification(storyName: String) {
        Logger.d(ANALYTICS_EVENTS, " :openPlayerByNotification(), title :$storyName")

        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, storyName)
        sendFirebaseEvent(FIREBASE_OPEN_PLAYER_BY_NOTIFICATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = storyName
        sendAdTraceEvent(AD_TRACE_OPEN_PLAYER_BY_NOTIFICATION, hashMap)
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

    fun userChangedNightMode(mode: String) {
        Logger.d(ANALYTICS_EVENTS, " :userChangedNightMode(), title :$mode")

        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, mode)
        sendFirebaseEvent(FIREBASE_CHANGE_NIGHT_MODE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = mode
        sendAdTraceEvent(AD_TRACE_CHANGE_NIGHT_MODE, hashMap)
    }

    fun openListPageEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openListPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_LIST_PAGE)
    }

    fun openNewsPageEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openNewsPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_NEWS_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_NEWS_PAGE)
    }


    fun bannerClickedEvent(bannerLink: String) {
        Logger.d(ANALYTICS_EVENTS, " :bannerClickedEvent() , bannerLink is :$bannerLink")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, bannerLink)
        }
        sendFirebaseEvent(FIREBASE_BANNER_CLICKED, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = bannerLink
        sendAdTraceEvent(AD_TRACE_FIREBASE_BANNER_CLICKED, hashMap)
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

    fun openHomePageScreenTimeEvent(time: String) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :openHomePageScreenTimeEvent(), screenTime = $time"
        )
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, time)
        }
        sendFirebaseEvent(FIREBASE_OPEN_HOME_PAGE_SCREEN_TIME, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = time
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

    fun emptyNameError() {
        Logger.d(ANALYTICS_EVENTS, " :emptyNameError()")
        sendFirebaseEvent(FIREBASE_EMPTY_NAME_ERROR)
        sendAdTraceEvent(AD_TRACE_EMPTY_NAME_ERROR)
    }

    fun sendMobileNumber() {
        Logger.d(ANALYTICS_EVENTS, " :sendMobileNumber()")
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
        sendAdTraceEvent(AD_TRACE_SEND_MOBILE_NUMBER)
    }

    fun emptyAgeError() {
        Logger.d(ANALYTICS_EVENTS, " :emptyAgeError()")
        sendFirebaseEvent(FIREBASE_EMPTY_AGE_ERROR)
        sendAdTraceEvent(AD_TRACE_EMPTY_AGE_ERROR)
    }

    fun selectChildToLoginEvent() {
        Logger.d(ANALYTICS_EVENTS, " :selectChildToLoginEvent()")
        sendFirebaseEvent(FIREBASE_SELECT_CHILD_TO_LOGIN)
        sendAdTraceEvent(AD_TRACE_SELECT_CHILD_TO_LOGIN)
    }

    fun registeredChildAge(age: String) {
        Logger.d(ANALYTICS_EVENTS, " :registeredChildAge(), age : $age")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, age)
        }
        sendFirebaseEvent(FIREBASE_REGISTERED_CHILD_AGE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = age
        sendAdTraceEvent(AD_TRACE_REGISTERED_CHILD_AGE, hashMap)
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

    fun logOut() {
        Logger.d(ANALYTICS_EVENTS, " :logOut()")
        sendFirebaseEvent(FIREBASE_LOG_OUT)
        sendAdTraceEvent(AD_TRACE_LOG_OUT)
    }

    fun moreThanTwoChildrenLimit() {
        Logger.d(ANALYTICS_EVENTS, " :moreThanTwoChildrenLimit()")
        sendFirebaseEvent(FIREBASE_MORE_THAN_TWO_CHILDREN_LIMIT)
        sendAdTraceEvent(AD_TRACE_MORE_THAN_TWO_CHILDREN_LIMIT)
    }

    fun openSearchPage() {
        Logger.d(ANALYTICS_EVENTS, " :openSearchPage()")
        sendFirebaseEvent(FIREBASE_OPEN_SEARCH_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_SEARCH_PAGE)
    }

    fun clickOnVoiceSearch() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnVoiceSearch()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_VOICE_SEARCH)
        sendAdTraceEvent(AD_TRACE_CLICK_ON_VOICE_SEARCH)
    }


    fun arriveEndOfStoriesListEvent(category: String) {
        Logger.d(ANALYTICS_EVENTS, " :arriveEndOfStoriesListEvent(), category :$category")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, category)
        }
        sendFirebaseEvent(FIREBASE_ARRIVE_END_OF_STORIES_LIST, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = category
        sendAdTraceEvent(AD_TRACE_ARRIVE_END_OF_STORIES_LIST, hashMap)
    }

    fun openLoginFromClickOnFavePagePage() {
        Logger.d(ANALYTICS_EVENTS, " :openLoginFromClickOnFavePagePage()")
        sendFirebaseEvent(FIREBASE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE)
    }

    fun guestOpenLoginPageFromStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :guestOpenLoginPageFromStory(), title :$title")

        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY, hashMap)
    }

    fun guestWantToPlayMoreFreeStoryEvent() {
        Logger.d(ANALYTICS_EVENTS, " :guestWantToPlayMoreFreeStoryEvent()")
        sendFirebaseEvent(FIREBASE_GUEST_WANT_MORE_FREE_STORY)
        sendAdTraceEvent(AD_TRACE_GUEST_WANT_MORE_FREE_STORY)
    }

    fun openStoryAsGuestEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :guestClickOnStory(), title :$title")

        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_AS_GUEST, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_OPEN_STORY_AS_GUEST, hashMap)
    }

    fun openFavePage() {
        Logger.d(ANALYTICS_EVENTS, " :openFavePage()")
        sendFirebaseEvent(FIREBASE_OPEN_FAVE_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_FAVE_PAGE)
    }

    fun sendPlayerWentBackgroundEvent(storyName: String) {
        Logger.d(ANALYTICS_EVENTS, " :playerWentBackground(), title :$storyName")

        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, storyName)
        sendFirebaseEvent(FIREBASE_PLAYER_WENT_BACKGROUND, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = storyName
        sendAdTraceEvent(AD_TRACE_PLAYER_WENT_BACKGROUND, hashMap)
    }

    fun addFavoriteStory(entityId: Long, title: String?, place: DetailsPlace) {
        Logger.d(ANALYTICS_EVENTS, " :addFavoriteStory()")

        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.LOCATION, place.place)
        }
        sendFirebaseEvent(FIREBASE_ADD_FAVORITE_STORY, bundle)


        val hashMap = HashMap<String, String>()
        title?.let {
            hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        }
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        hashMap[FirebaseAnalytics.Param.LOCATION] = place.place

        sendAdTraceEvent(AD_TRACE_ADD_FAVORITE_STORY, hashMap)
    }

    fun removeFavoriteStory(entityId: Long, title: String?, place: DetailsPlace) {
        Logger.d(ANALYTICS_EVENTS, " :removeFavoriteStory()")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.LOCATION, place.place)
        }
        sendFirebaseEvent(FIREBASE_REMOVE_FAVORITE_STORY, bundle)

        val hashMap = HashMap<String, String>()
        title?.let {
            hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        }
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        hashMap[FirebaseAnalytics.Param.LOCATION] = place.place

        sendAdTraceEvent(AD_TRACE_REMOVE_FAVORITE_STORY, hashMap)
    }

    fun clickOnMuteUnMuteButtonEvent(muteState: String) {
        Logger.d(ANALYTICS_EVENTS, " :clickOnMuteUnMuteButtonEvent() , mute state : $muteState")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, muteState)
        }
        sendFirebaseEvent(FIREBASE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = muteState
        sendAdTraceEvent(AD_TRACE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON, hashMap)
    }

    fun searchStoryEvent(searchWord: String, searchType: SearchType) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :searchStoryEvent(), searchWord :$searchWord, searchType: $searchType"
        )
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType.searchType)
        }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType.searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY, hashMap)
    }

    fun searchStoryErrorEvent(searchWord: String, error: String, searchType: SearchType) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :searchStoryErrorEvent(), searchWord :$searchWord, error: $error, searchType: $searchType"
        )
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType.searchType)
        }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY_ERROR, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType.searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY_ERROR, hashMap)
    }

    fun searchStoryResultEvent(searchWord: String, foundStoriesCount: Int, searchType: SearchType) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :searchStoryResultEvent(), searchWord :$searchWord,  foundStoriesCount: $foundStoriesCount, searchType: $searchType"
        )
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
            putString(FirebaseAnalytics.Param.NUMBER_OF_ROOMS, foundStoriesCount.toString())
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType.searchType)
        }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY_RESULT, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.NUMBER_OF_ROOMS] = foundStoriesCount.toString()
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType.searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY_RESULT, hashMap)
    }

    fun searchStoryResultByZeroValueEvent(searchWord: String, searchType: SearchType) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :searchStoryResultByZeroValueEvent(), searchWord :$searchWord, searchType: $searchType"
        )
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType.searchType)
        }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY_RESULT_BY_ZERO_VALUE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType.searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY_RESULT_BY_ZERO_VALUE, hashMap)
    }

    fun userChangedStorySliderEvent(ssoId: String, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :userChangedStorySlider(), title :$title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.CAMPAIGN, ssoId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_STORY_SLIDER_CHANGED_BY_USER, bundle)


        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.CAMPAIGN] = ssoId
        sendAdTraceEvent(AD_TRACE_STORY_SLIDER_CHANGED_BY_USER, hashMap)
    }


    fun storyEndedEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :storyEndedEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_STORY_ENDED, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_STORY_ENDED, hashMap)
    }

    fun selectCategoryEvent(category: String) {
        Logger.d(ANALYTICS_EVENTS, " :selectCategoryEvent(), category :$category")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, category)
        }
        sendFirebaseEvent(FIREBASE_SELECT_CATEGORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = category
        sendAdTraceEvent(AD_TRACE_SELECT_CATEGORY, hashMap)
    }

    fun selectSubCategoryEvent(subCategory: String) {
        Logger.d(ANALYTICS_EVENTS, " :selectSubCategoryEvent(), subCategory :$subCategory")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, subCategory)
        }
        sendFirebaseEvent(FIREBASE_SELECT_SUB_CATEGORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = subCategory
        sendAdTraceEvent(AD_TRACE_SELECT_SUB_CATEGORY, hashMap)
    }

    fun openDownloadPageEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openDownloadPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_DOWNLOAD_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_DOWNLOAD_PAGE)
    }

    fun showStoryText() {
        Logger.d(ANALYTICS_EVENTS, " :showStoryText()")
        sendFirebaseEvent(FIREBASE_SHOW_STORY_TEXT)
        sendAdTraceEvent(AD_TRACE_SHOW_STORY_TEXT)
    }

    fun showStoryInfo() {
        Logger.d(ANALYTICS_EVENTS, " :showStoryInfo()")
        sendFirebaseEvent(FIREBASE_SHOW_STORY_INFO)
        sendAdTraceEvent(AD_TRACE_SHOW_STORY_INFO)
    }

    fun startDownloadStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :startDownloadStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_START_DOWNLOAD, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_START_DOWNLOAD, hashMap)
    }

    fun deleteDownloadedStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :deleteDownloadStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_DELETE_DOWNLOAD, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_DELETE_DOWNLOADED_STORY, hashMap)
    }

    fun pauseDownloadedStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :pauseDownloadedStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PAUSE_DOWNLOAD, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_PAUSE_DOWNLOADED_STORY, hashMap)
    }

    fun resumeDownloadedStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :resumeDownloadedStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_RESUME_DOWNLOAD, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_RESUME_DOWNLOADED_STORY, hashMap)
    }

    fun downloadStoryErrorEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :downloadStoryErrorEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_ERROR, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_DOWNLOAD_ERROR, hashMap)
    }

    fun freeDownloadLimitReachedEvent(entityId: Long, title: String, freeDownloadLimitCount: Int) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :freeDownloadLimitReachedEvent(), title :$title, freeDownloadLimitCount: $freeDownloadLimitCount"
        )
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putInt(FirebaseAnalytics.Param.LEVEL, freeDownloadLimitCount)
        }
        sendFirebaseEvent(FIREBASE_FREE_DOWNLOAD_LIMIT_REACHED, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        hashMap[FirebaseAnalytics.Param.LEVEL] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_FREE_DOWNLOAD_LIMIT_REACHED, hashMap)
    }

    fun downloadStoryDoneEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :downloadStoryDoneEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_DONE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_DOWNLOAD_DONE, hashMap)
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

    fun sendFromEnterToFirstPlaySession() {
        startSession(FIREBASE_FROM_ENTER_TO_FIRST_PLAY_DURATION)
    }

    fun fromEnterToFirstPlayDurationEvent() {
        val startTime = getSession(FIREBASE_FROM_ENTER_TO_FIRST_PLAY_DURATION) ?: return
        val durationSec = (System.currentTimeMillis() - startTime)/1000

        Logger.d(ANALYTICS_EVENTS, " :fromEnterToFirstPlayDurationEvent(), duration :$durationSec")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, durationSec.toString())
        }
        sendFirebaseEvent(FIREBASE_FROM_ENTER_TO_FIRST_PLAY_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = durationSec.toString()
        sendAdTraceEvent(AD_TRACE_FROM_ENTER_TO_FIRST_PLAY_DURATION, hashMap)
    }

    fun userRegisterDurationEvent(duration: Int) {
        Logger.d(ANALYTICS_EVENTS, " :userRegisterDurationEvent(), duration :$duration")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString())
        }
        sendFirebaseEvent(FIREBASE_USER_REGISTER_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_USER_REGISTER_DURATION, hashMap)
    }

    fun storyRegisterDurationEvent(duration: Int) {
        Logger.d(ANALYTICS_EVENTS, " :storyRegisterDurationEvent(), duration :$duration")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString())
        }
        sendFirebaseEvent(FIREBASE_STORY_REGISTER_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_STORY_REGISTER_DURATION, hashMap)
    }

    fun storyPreparationDurationEvent(duration: Int) {
        Logger.d(ANALYTICS_EVENTS, " :storyPreparationDurationEvent(), duration :$duration")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString())
        }
        sendFirebaseEvent(FIREBASE_STORY_PREPARATION_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_STORY_PREPARATION_DURATION, hashMap)
    }

    fun storyDownloadDurationEvent(duration: Int) {
        Logger.d(ANALYTICS_EVENTS, " :storyDownloadDurationEvent(), duration :$duration")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString())
        }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_STORY_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_DOWNLOAD_STORY_DURATION, hashMap)
    }

    fun rateStoryEvent(title: String) {
        Logger.d(ANALYTICS_EVENTS, " :rateStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_RATE_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(AD_TRACE_RATE_STORY, hashMap)
    }

    enum class DetailsPlace(val place: String) {
        MAIN_POP_UP("Main Activity Pop Up"),
        DETAILS_ACTIVITY("Details Activity")
    }

    enum class SearchType(val searchType: String) {
        SEARCH_TYPE_VOICE("search type voice"),
        SEARCH_TYPE_TEXT("search type text"),
    }

    enum class StoryStationType(val storyStationType: String) {
        FROM_HOME_ACTIVITY_DETAIL("from home activity detail"),
        FROM_HOME_ACTIVITY_DEEPLINK("from home activity deeplink"),
        FROM_FAV_ACTIVITY("from favorite activity"),
        FROM_DOWNLOAD_ACTIVITY("from download activity"),
        FROM_LIST_ACTIVITY("from list activity"),
        FROM_CAMPAIGN_ACTIVITY("from campaign activity"),
        FROM_NEWS_ACTIVITY("from news activity"),
        FROM_SEARCH_ACTIVITY("from search activity"),
        FROM_SEARCH_ACTIVITY_SUGGESTED_LIST("from search activity suggested list"),
        FROM_PLAYER_ACTIVITY_SUGGESTED_LIST("from player activity suggested list"),
        FROM_LOGIN_ACTIVITY_AS_GUEST("from login activity as guest"),
        NOT_SET("station not set"),
    }
}