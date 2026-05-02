package ir.kidzyland.story.util

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceEvent
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.story.view.utils.AppLog
import javax.inject.Inject
import javax.inject.Singleton

/** Send event to Firebase and Metrix */
@Singleton
class EventManager @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) {
    companion object {
        private const val ANALYTICS_EVENTS = "Events"

        // Firebase

        // play story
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
        private const val FIREBASE_SEND_OTP_CODE = "send_OTP_code"
        private const val FIREBASE_GET_TOKEN = "get_token"
        private const val FIREBASE_LOG_OUT = "log_out"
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

        // challenge
        private const val FIREBASE_CHALLENGE_DETAIL_VIEW = "challenge_detail_view"
        private const val FIREBASE_CHALLENGE_START_ANSWER = "challenge_start"
        private const val FIREBASE_CHALLENGE_SUBMIT_ANSWER = "challenge_submit"
        private const val FIREBASE_CHALLENGE_ERROR = "challenge_error"
        private const val FIREBASE_CHALLENGE_WINNER_SHOW = "challenge_winner_show"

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
        private const val AD_TRACE_SEND_OTP_CODE = "2mcw10"
        private const val AD_TRACE_GET_TOKEN = "y7cy56"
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

        private const val AD_TRACE_STORY_ENDED = "x3rwfm"
        private const val AD_TRACE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON = "sizoc3"
        private const val AD_TRACE_ADD_FAVORITE_STORY = "nc1vos"
        private const val AD_TRACE_REMOVE_FAVORITE_STORY = "8gyukw"
        private const val AD_TRACE_OPEN_FAVE_PAGE = "nr8ufd"
        private const val AD_TRACE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE = "qjd3ag"
        private const val AD_TRACE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY = "krb787"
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

        // challenge
        private const val ADTRACE_CHALLENGE_DETAIL_VIEW = "rk48rx"
        private const val ADTRACE_CHALLENGE_START = "izw6d1"
        private const val ADTRACE_CHALLENGE_SUBMIT_ANSWER = "rdbu6u"
        private const val ADTRACE_CHALLENGE_ERROR = "2fc0pr"
        private const val ADTRACE_CHALLENGE_WINNER_SHOW = "x93kwy"
    }

    private var sessions: Set<Pair<String, Long>> = setOf()

    private fun startSession(eventKey: String) {
        sessions = sessions.plus(eventKey to System.currentTimeMillis())
    }

    private fun getSession(eventKey: String): Long? {
        return sessions
            .firstOrNull { it.first == eventKey }
            ?.let {
                sessions = sessions.minus(it)
                it.second
            }
            ?: run {
                AppLog.d(
                    "${ANALYTICS_EVENTS} =>> Event $eventKey is not started! Call startSession first."
                )
                null
            }
    }

    fun loginReasonOpen() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :loginReasonOpen()")
        sendFirebaseEvent(FIREBASE_LOGIN_REASON_OPEN)
        sendAdTraceEvent(AD_TRACE_LOGIN_REASON_OPEN)
    }

    fun sendScreenViewEvent(screenName: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :sendScreenViewEvent() , screenName = $screenName")
        if (!BuildConfig.DEBUG) {
            val bundle = Bundle()
            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        }
    }

    fun loginAsDependentUser() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        sendAdTraceEvent(AD_TRACE_LOGIN_DEPENDENT_USER)
    }

    fun loginAsAdult() {
        AppLog.d("${ANALYTICS_EVENTS} =>> ${FIREBASE_LOGIN_AS_ADULT}")
        sendFirebaseEvent(FIREBASE_LOGIN_AS_ADULT)
    }

    fun loginAsOnlyChild() {
        AppLog.d("${ANALYTICS_EVENTS} =>> ${FIREBASE_LOGIN_AS_ONLY_CHILD}")
        sendFirebaseEvent(FIREBASE_LOGIN_AS_ONLY_CHILD)
    }

    fun selectFromChildren() {
        AppLog.d("${ANALYTICS_EVENTS} =>> ${FIREBASE_SELECT_FROM_CHILDREN}")
        sendFirebaseEvent(FIREBASE_SELECT_FROM_CHILDREN)
    }

    fun clickOnSwitchAccount() {
        AppLog.d("${ANALYTICS_EVENTS} =>> ${FIREBASE_CLICK_ON_SWITCH_ACCOUNT}")
        sendFirebaseEvent(Companion.FIREBASE_CLICK_ON_SWITCH_ACCOUNT)
    }

    fun childSwitchedSuccessful() {
        AppLog.d("${ANALYTICS_EVENTS} =>> ${FIREBASE_CHILD_SWITCHED_SUCCESSFUL}")
        sendFirebaseEvent(FIREBASE_CHILD_SWITCHED_SUCCESSFUL)
    }

    fun loginReasonDismissed() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :loginReasonDismissed()")
        sendFirebaseEvent(FIREBASE_LOGIN_REASON_DISMISSED)
        sendAdTraceEvent(AD_TRACE_LOGIN_REASON_DISMISSED)
    }

    fun loginReasonRegisterClicked() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :loginButtonClicked()")
        sendFirebaseEvent(FIREBASE_LOGIN_REASON_REGISTER_CLICKED)
        sendAdTraceEvent(AD_TRACE_LOGIN_REASON_REGISTER_CLICKED)
    }

    fun mobileNumberError(errorType: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :mobileNumberError() , error type : $errorType")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, errorType) }
        sendFirebaseEvent(FIREBASE_MOBILE_NUMBER_ERROR, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = errorType
        sendAdTraceEvent(AD_TRACE_MOBILE_NUMBER_ERROR, hashMap)
    }

    fun backPressedOnMobileEntryPage() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :backPressedOnMobileEntryPage()")
        sendFirebaseEvent(FIREBASE_BACK_PRESSED_ON_MOBIL_ENTRY_PAGE)
        sendAdTraceEvent(AD_TRACE_BACK_PRESSED_ON_MOBIL_ENTRY_PAGE)
    }

    fun emptyOTPCodeError() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :emptyOTPCodeError()")
        sendFirebaseEvent(FIREBASE_EMPTY_OTP_CODE_ERROR)
        sendAdTraceEvent(AD_TRACE_EMPTY_OTP_CODE_ERROR)
    }

    fun enterCompleteOTPCodeError() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :enterCompleteOTPCodeError()")
        sendFirebaseEvent(FIREBASE_ENTER_COMPLETE_OTP_CODE_ERROR)
        sendAdTraceEvent(AD_TRACE_ENTER_COMPLETE_OTP_CODE_ERROR)
    }

    fun wrongOrExpiredOTPCodeError() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :wrongOrExpiredOTPCodeError()")
        sendFirebaseEvent(FIREBASE_WRONG_OR_EXPIRED_OTP_CODE_ERROR)
        sendAdTraceEvent(AD_TRACE_WRONG_OR_EXPIRED_OTP_CODE_ERROR)
    }

    fun userLoginError() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :loginError()")
        sendFirebaseEvent(FIREBASE_LOGIN_ERROR)
        sendAdTraceEvent(AD_TRACE_LOGIN_ERROR)
    }

    fun userSignUpError() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :userSignUpError()")
        sendFirebaseEvent(FIREBASE_SIGN_UP_ERROR)
        sendAdTraceEvent(AD_TRACE_SIGN_UP_ERROR)
    }

    fun sendOTPCodeAgain() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :sendOTPCodeAgain()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE_AGAIN)
        sendAdTraceEvent(AD_TRACE_SEND_OTP_CODE_AGAIN)
    }

    fun confirmOTPCode() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :confirmOTPCode()")
        sendFirebaseEvent(FIREBASE_CONFIRM_OTP_CODE)
        sendAdTraceEvent(AD_TRACE_CONFIRM_OTP_CODE)
    }

    fun searchFromCategory() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :searchFromCategory()")
        sendFirebaseEvent(FIREBASE_SEARCH_FROM_CATEGORY)
        sendAdTraceEvent(AD_TRACE_SEARCH_FROM_CATEGORY)
    }

    fun searchFromHomePage() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :searchFromHomePage()")
        sendFirebaseEvent(FIREBASE_SEARCH_FROM_HOME_PAGE)
        sendAdTraceEvent(AD_TRACE_SEARCH_FROM_HOME_PAGE)
    }

    fun signupAsDependentUser() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :registerAsDependentUser()")
        sendFirebaseEvent(FIREBASE_SIGNUP_DEPENDENT_USER)
        sendAdTraceEvent(AD_TRACE_SIGNUP_DEPENDENT_USER)
    }

    fun clickOnAboutUs() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :clickOnAboutUs()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_ABOUT_US)
        sendAdTraceEvent(AD_TRACE_CLICK_ON_ABOUT_US)
    }

    fun clickOnPrivacyPolicy() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :clickOnPrivacyPolicy()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_PRIVACY)
        sendAdTraceEvent(AD_TRACE_CLICK_ON_PRIVACY)
    }

    fun playStoryEvent(entityId: Long, title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :playStoryEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openSubmittedStoryEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_OPEN_SUBMITTED_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(AD_TRACE_OPEN_SUBMITTED_STORY, hashMap)
    }

    fun playSubmittedStoryEvent(title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :playSubmittedStoryEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_PLAY_SUBMITTED_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(AD_TRACE_PLAY_SUBMITTED_STORY, hashMap)
    }

    fun openStoryByStationEvent(title: String, stationType: StoryStationType) {
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :openStoryByStationEvent(), title: String :$title: String, stationType: $stationType"
        )
        val bundle =
            Bundle().apply {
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
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :playStoryByStationEvent(), title: String :$title: String, stationType: $stationType"
        )
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openPlayerByNotification(), title :$storyName")

        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, storyName)
        sendFirebaseEvent(FIREBASE_OPEN_PLAYER_BY_NOTIFICATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = storyName
        sendAdTraceEvent(AD_TRACE_OPEN_PLAYER_BY_NOTIFICATION, hashMap)
    }

    fun playStoryErrorEvent(entityId: Long, title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :playStoryErrorEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :registerStoryErrorEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :playStoryScreenTimeEvent(), title :$title, screenTime = $screenTimeInMillis"
        )
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :userChangedNightMode(), title :$mode")

        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, mode)
        sendFirebaseEvent(FIREBASE_CHANGE_NIGHT_MODE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = mode
        sendAdTraceEvent(AD_TRACE_CHANGE_NIGHT_MODE, hashMap)
    }

    fun openListPageEvent() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openListPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_LIST_PAGE)
    }

    fun bannerClickedEvent(bannerLink: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :bannerClickedEvent() , bannerLink is :$bannerLink")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, bannerLink) }
        sendFirebaseEvent(FIREBASE_BANNER_CLICKED, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = bannerLink
        sendAdTraceEvent(AD_TRACE_FIREBASE_BANNER_CLICKED, hashMap)
    }

    fun openListPageErrorEvent() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openListPageErrorEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_LIST_PAGE_ERROR)
        sendAdTraceEvent(AD_TRACE_OPEN_LIST_PAGE_ERROR)
    }

    fun openHomePageErrorEvent() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openHomePageErrorEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_HOME_PAGE_ERROR)
        sendAdTraceEvent(AD_TRACE_OPEN_HOME_PAGE_ERROR)
    }

    fun openHomePageScreenTimeEvent(time: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openHomePageScreenTimeEvent(), screenTime = $time")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, time) }
        sendFirebaseEvent(FIREBASE_OPEN_HOME_PAGE_SCREEN_TIME, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = time
        sendAdTraceEvent(AD_TRACE_OPEN_HOME_PAGE_SCREEN_TIME, hashMap)
    }

    fun clickOnShare(title: String, entityId: Long) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :clickOnShare(), title : $title")
        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.ITEM_NAME, title)
                putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            }
        sendFirebaseEvent(FIREBASE_CLICK_ON_SHARE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_CLICK_ON_SHARE, hashMap)
    }

    fun sendMobileNumber() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :sendMobileNumber()")
        sendFirebaseEvent(FIREBASE_SEND_MOBILE_NUMBER)
        sendAdTraceEvent(AD_TRACE_SEND_MOBILE_NUMBER)
    }

    fun selectChildToLoginEvent() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :selectChildToLoginEvent()")
        sendFirebaseEvent(FIREBASE_SELECT_CHILD_TO_LOGIN)
        sendAdTraceEvent(AD_TRACE_SELECT_CHILD_TO_LOGIN)
    }

    fun sendOtpCode() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :sendOtpCode()")
        sendFirebaseEvent(FIREBASE_SEND_OTP_CODE)
        sendAdTraceEvent(AD_TRACE_SEND_OTP_CODE)
    }

    fun getToken() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :getToken()")
        sendFirebaseEvent(FIREBASE_GET_TOKEN)
        sendAdTraceEvent(AD_TRACE_GET_TOKEN)
    }

    fun logOut() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :logOut()")
        sendFirebaseEvent(FIREBASE_LOG_OUT)
        sendAdTraceEvent(AD_TRACE_LOG_OUT)
    }

    fun openSearchPage() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openSearchPage()")
        sendFirebaseEvent(FIREBASE_OPEN_SEARCH_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_SEARCH_PAGE)
    }

    fun clickOnVoiceSearch() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :clickOnVoiceSearch()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_VOICE_SEARCH)
        sendAdTraceEvent(AD_TRACE_CLICK_ON_VOICE_SEARCH)
    }

    fun arriveEndOfStoriesListEvent(category: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :arriveEndOfStoriesListEvent(), category :$category")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, category) }
        sendFirebaseEvent(FIREBASE_ARRIVE_END_OF_STORIES_LIST, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = category
        sendAdTraceEvent(AD_TRACE_ARRIVE_END_OF_STORIES_LIST, hashMap)
    }

    fun openLoginFromClickOnFavePagePage() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openLoginFromClickOnFavePagePage()")
        sendFirebaseEvent(FIREBASE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE)
    }

    fun guestOpenLoginPageFromStoryEvent(entityId: Long, title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :guestOpenLoginPageFromStory(), title :$title")

        val bundle =
            Bundle().apply {
                putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
                putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            }
        sendFirebaseEvent(FIREBASE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY, hashMap)
    }

    fun openFavePage() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openFavePage()")
        sendFirebaseEvent(FIREBASE_OPEN_FAVE_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_FAVE_PAGE)
    }

    fun sendPlayerWentBackgroundEvent(storyName: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :playerWentBackground(), title :$storyName")

        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, storyName)
        sendFirebaseEvent(FIREBASE_PLAYER_WENT_BACKGROUND, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = storyName
        sendAdTraceEvent(AD_TRACE_PLAYER_WENT_BACKGROUND, hashMap)
    }

    fun addFavoriteStory(entityId: Long, title: String?, place: DetailsPlace) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :addFavoriteStory()")

        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.ITEM_NAME, title)
                putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
                putString(FirebaseAnalytics.Param.LOCATION, place.place)
            }
        sendFirebaseEvent(FIREBASE_ADD_FAVORITE_STORY, bundle)

        val hashMap = HashMap<String, String>()
        title?.let { hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title }
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        hashMap[FirebaseAnalytics.Param.LOCATION] = place.place

        sendAdTraceEvent(AD_TRACE_ADD_FAVORITE_STORY, hashMap)
    }

    fun removeFavoriteStory(entityId: Long, title: String?, place: DetailsPlace) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :removeFavoriteStory()")
        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.ITEM_NAME, title)
                putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
                putString(FirebaseAnalytics.Param.LOCATION, place.place)
            }
        sendFirebaseEvent(FIREBASE_REMOVE_FAVORITE_STORY, bundle)

        val hashMap = HashMap<String, String>()
        title?.let { hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title }
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        hashMap[FirebaseAnalytics.Param.LOCATION] = place.place

        sendAdTraceEvent(AD_TRACE_REMOVE_FAVORITE_STORY, hashMap)
    }

    fun clickOnMuteUnMuteButtonEvent(muteState: String) {
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :clickOnMuteUnMuteButtonEvent() , mute state : $muteState"
        )
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, muteState) }
        sendFirebaseEvent(FIREBASE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = muteState
        sendAdTraceEvent(AD_TRACE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON, hashMap)
    }

    fun searchStoryEvent(searchWord: String, searchType: String) {
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :searchStoryEvent(), searchWord :$searchWord, searchType: $searchType"
        )
        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
                putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType)
            }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY, hashMap)
    }

    fun searchStoryErrorEvent(searchWord: String, error: String, searchType: String) {
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :searchStoryErrorEvent(), searchWord :$searchWord, error: $error, searchType: $searchType"
        )
        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
                putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType)
            }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY_ERROR, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY_ERROR, hashMap)
    }

    fun searchStoryResultEvent(searchWord: String, searchType: String) {
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :searchStoryResultEvent(), searchWord :$searchWord , searchType: $searchType"
        )
        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
                putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType)
            }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY_RESULT, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY_RESULT, hashMap)
    }

    fun searchStoryResultByZeroValueEvent(searchWord: String, searchType: String) {
        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :searchStoryResultByZeroValueEvent(), searchWord :$searchWord, searchType: $searchType"
        )
        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.ITEM_NAME, searchWord)
                putString(FirebaseAnalytics.Param.CONTENT_TYPE, searchType)
            }
        sendFirebaseEvent(FIREBASE_SEARCH_STORY_RESULT_BY_ZERO_VALUE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = searchWord
        hashMap[FirebaseAnalytics.Param.CONTENT_TYPE] = searchType
        sendAdTraceEvent(AD_TRACE_SEARCH_STORY_RESULT_BY_ZERO_VALUE, hashMap)
    }

    fun userChangedStorySliderEvent(ssoId: String, title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :userChangedStorySlider(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :storyEndedEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :selectCategoryEvent(), category :$category")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, category) }
        sendFirebaseEvent(FIREBASE_SELECT_CATEGORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = category
        sendAdTraceEvent(AD_TRACE_SELECT_CATEGORY, hashMap)
    }

    fun selectSubCategoryEvent(subCategory: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :selectSubCategoryEvent(), subCategory :$subCategory")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, subCategory) }
        sendFirebaseEvent(FIREBASE_SELECT_SUB_CATEGORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = subCategory
        sendAdTraceEvent(AD_TRACE_SELECT_SUB_CATEGORY, hashMap)
    }

    fun openDownloadPageEvent() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :openDownloadPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_DOWNLOAD_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_DOWNLOAD_PAGE)
    }

    fun showStoryText() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :showStoryText()")
        sendFirebaseEvent(FIREBASE_SHOW_STORY_TEXT)
        sendAdTraceEvent(AD_TRACE_SHOW_STORY_TEXT)
    }

    fun showStoryInfo() {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :showStoryInfo()")
        sendFirebaseEvent(FIREBASE_SHOW_STORY_INFO)
        sendAdTraceEvent(AD_TRACE_SHOW_STORY_INFO)
    }

    fun startDownloadStoryEvent(entityId: Long, title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :startDownloadStoryEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :deleteDownloadStoryEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :pauseDownloadedStoryEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :resumeDownloadedStoryEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
        AppLog.d("${ANALYTICS_EVENTS} =>>  :downloadStoryErrorEvent(), title :$title")
        val bundle =
            Bundle().apply {
                putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
                putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_ERROR, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_DOWNLOAD_ERROR, hashMap)
    }

    fun downloadStoryDoneEvent(entityId: Long, title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :downloadStoryDoneEvent(), title :$title")
        val bundle =
            Bundle().apply {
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
            AdTrace.trackEvent(
                AdTraceEvent(key).apply { hashMap?.forEach { addEventParameter(it.key, it.value) } }
            )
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
        val durationSec = (System.currentTimeMillis() - startTime) / 1000

        AppLog.d(
            "${ANALYTICS_EVENTS} =>>  :fromEnterToFirstPlayDurationEvent(), duration :$durationSec"
        )
        val bundle =
            Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, durationSec.toString()) }
        sendFirebaseEvent(FIREBASE_FROM_ENTER_TO_FIRST_PLAY_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = durationSec.toString()
        sendAdTraceEvent(AD_TRACE_FROM_ENTER_TO_FIRST_PLAY_DURATION, hashMap)
    }

    fun userRegisterDurationEvent(duration: Int) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :userRegisterDurationEvent(), duration :$duration")
        val bundle =
            Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString()) }
        sendFirebaseEvent(FIREBASE_USER_REGISTER_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_USER_REGISTER_DURATION, hashMap)
    }

    fun storyRegisterDurationEvent(duration: Int) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :storyRegisterDurationEvent(), duration :$duration")
        val bundle =
            Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString()) }
        sendFirebaseEvent(FIREBASE_STORY_REGISTER_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_STORY_REGISTER_DURATION, hashMap)
    }

    fun storyPreparationDurationEvent(duration: Int) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :storyPreparationDurationEvent(), duration :$duration")
        val bundle =
            Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString()) }
        sendFirebaseEvent(FIREBASE_STORY_PREPARATION_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_STORY_PREPARATION_DURATION, hashMap)
    }

    fun storyDownloadDurationEvent(duration: Int) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :storyDownloadDurationEvent(), duration :$duration")
        val bundle =
            Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, duration.toString()) }
        sendFirebaseEvent(FIREBASE_DOWNLOAD_STORY_DURATION, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = duration.toString()
        sendAdTraceEvent(AD_TRACE_DOWNLOAD_STORY_DURATION, hashMap)
    }

    fun rateStoryEvent(title: String) {
        AppLog.d("${ANALYTICS_EVENTS} =>>  :rateStoryEvent(), title :$title")
        val bundle = Bundle().apply { putString(FirebaseAnalytics.Param.ITEM_NAME, title) }
        sendFirebaseEvent(FIREBASE_RATE_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        sendAdTraceEvent(AD_TRACE_RATE_STORY, hashMap)
    }

    enum class DetailsPlace(val place: String) {
        MAIN_POP_UP("Main Activity Pop Up"),
        DETAILS_ACTIVITY("Details Activity"),
    }

    enum class StoryStationType(val storyStationType: String) {
        FROM_HOME_ACTIVITY_DETAIL("from home activity detail"),
        FROM_HOME_ACTIVITY_DEEPLINK("from home activity deeplink"),
        FROM_FAV_ACTIVITY("from favorite activity"),
        FROM_DOWNLOAD_ACTIVITY("from download activity"),
        FROM_LIST_ACTIVITY("from list activity"),
        FROM_SEARCH_ACTIVITY("from search activity"),
        FROM_SEARCH_ACTIVITY_SUGGESTED_LIST("from search activity suggested list"),
        FROM_PLAYER_ACTIVITY_SUGGESTED_LIST("from player activity suggested list"),
        NOT_SET("station not set"),
    }

    /** Challenge */
    fun challengeViewDetailEvent(
        challengeTitle: String,
        isActive: Boolean,
        isStart: Boolean,
        entryPoint: String,
    ) {
        val bundle =
            Bundle().apply {
                putString("name", challengeTitle)
                putString("is_active", isActive.toString())
                putString("is_start", isStart.toString())
                putString("entry_point", entryPoint)
            }
        sendFirebaseEvent(FIREBASE_CHALLENGE_DETAIL_VIEW, bundle)

        val hashMap =
            hashMapOf(
                "name" to challengeTitle,
                "is_active" to isActive.toString(),
                "is_start" to isStart.toString(),
                "entry_point" to entryPoint,
            )

        sendAdTraceEvent(ADTRACE_CHALLENGE_DETAIL_VIEW, hashMap)
    }

    fun challengeStartAnswerEvent(challengeTitle: String, questionType: String, progressStep: Int) {
        val bundle =
            Bundle().apply {
                putString("name", challengeTitle)
                putString("type", questionType)
                putString("progress_step", progressStep.toString())
            }
        sendFirebaseEvent(FIREBASE_CHALLENGE_START_ANSWER, bundle)
        val hashMap =
            hashMapOf(
                "name" to challengeTitle,
                "type" to questionType,
                "progress_step" to progressStep.toString(),
            )
        sendAdTraceEvent(ADTRACE_CHALLENGE_START, hashMap)
    }

    fun challengeSubmitAnswerEvent(challengeTitle: String) {
        val bundle = Bundle().apply { putString("name", challengeTitle) }
        sendFirebaseEvent(FIREBASE_CHALLENGE_SUBMIT_ANSWER, bundle)
        val hashMap = hashMapOf("name" to challengeTitle)
        sendAdTraceEvent(ADTRACE_CHALLENGE_SUBMIT_ANSWER, hashMap)
    }

    fun challengeErrorsEvent(errorMessage: String) {
        val bundle = Bundle().apply { putString("error_type", errorMessage) }
        sendFirebaseEvent(FIREBASE_CHALLENGE_ERROR, bundle)
        val hashMap = hashMapOf("error_type" to errorMessage)
        sendAdTraceEvent(ADTRACE_CHALLENGE_ERROR, hashMap)
    }

    fun challengeWinnerPageViewedEvent() {
        sendFirebaseEvent(FIREBASE_CHALLENGE_WINNER_SHOW)
        sendAdTraceEvent(ADTRACE_CHALLENGE_WINNER_SHOW)
    }
}
