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
        private const val FIREBASE_LOGIN_REASON_DISMISSED = "login_reason_dismissed"
        private const val FIREBASE_LOGIN_REASON_OPEN_STORY_AS_GUEST =
            "login_reason_open_story_as_guest"
        private const val FIREBASE_LOGIN_REASON_REGISTER_CLICKED = "login_reason_register_clicked"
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

        private const val FIREBASE_STORY_ENDED = "story_ended"
        private const val FIREBASE_PLAY_STORY_PER_SSO_ID = "play_story_per_sso_id"

        private const val FIREBASE_OPEN_SEARCH_PAGE = "open_search_page"
        private const val FIREBASE_SEARCH_STORY = "search_story"
        private const val FIREBASE_SEARCH_STORY_ERROR = "search_story_error"
        private const val FIREBASE_SEARCH_STORY_RESULT = "SEARCH_STORY_RESULT"
        private const val FIREBASE_PLAY_STORY_FROM_SEARCH = "play_story_from_search"
        private const val FIREBASE_OPEN_STORY_FROM_SEARCH_PAGE = "open_story_from_search_page"
        private const val FIREBASE_OPEN_SUGGESTED_STORY_FROM_SEARCH_PAGE =
            "OPEN_SUGGESTED_STORY_FROM_SEARCH_PAGE"

        private const val FIREBASE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON =
            "click_on_mute_un_mute_button"
        private const val FIREBASE_ADD_FAVORITE_STORY = "add_favorite_story"
        private const val FIREBASE_REMOVE_FAVORITE_STORY = "remove_favorite_story"
        private const val FIREBASE_OPEN_STORY_FROM_FAVORITE_PAGE = "open_story_from_favorite_page"
        private const val FIREBASE_OPEN_FAVE_PAGE = "open_fave_page"
        private const val FIREBASE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE =
            "open_login_from_click_on_fave_page"
        private const val FIREBASE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY =
            "guest_open_login_page_from_story"
        private const val FIREBASE_GUEST_CLICK_ON_STORY = "guest_click_on_story"
        private const val FIREBASE_ARRIVE_END_LIST_OF_STORIES = "arrive_list_of_stories"
        private const val FIREBASE_SELECT_CATEGORY = "click_category"
        private const val FIREBASE_OPEN_DOWNLOAD_PAGE = "open_download_page"
        private const val FIREBASE_START_DOWNLOAD = "start_download"
        private const val FIREBASE_PLAY_DOWNLOADED_STORY = "play_downloaded_story"
        private const val FIREBASE_DELETE_DOWNLOAD = "delete_download"
        private const val FIREBASE_DOWNLOAD_DONE = "download_done"
        private const val FIREBASE_DOWNLOAD_ERROR = "download_error"
        private const val FIREBASE_FREE_DOWNLOAD_LIMIT_REACHED = "free_download_limit_reached"
        private const val FIREBASE_STORY_SLIDER_CHANGED_BY_USER = "story_slider_changed_by_user"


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
        private const val AD_TRACE_LOGIN_REASON_DISMISSED = "v6y2g2"
        private const val AD_TRACE_LOGIN_REASON_OPEN_STORY_AS_GUEST = "94ec3y"
        private const val AD_TRACE_LOGIN_REASON_REGISTER_CLICKED = "1lnpog"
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
        private const val AD_TRACE_PLAY_STORY_FROM_SEARCH = "pw8kxo"
        private const val AD_TRACE_SEARCH_STORY = "o60kr2"
        private const val AD_TRACE_SEARCH_STORY_ERROR = "z1i0uw"
        private const val AD_TRACE_SEARCH_STORY_RESULT = "s4dbsp"
        private const val AD_TRACE_OPEN_SUGGESTED_STORY_FROM_SEARCH_PAGE = "wo860t"

        private const val AD_TRACE_STORY_ENDED = "x3rwfm"
        private const val AD_TRACE_PLAY_STORY_PER_SSO_ID = "3rny8a"
        private const val AD_TRACE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON = "sizoc3"
        private const val AD_TRACE_ADD_FAVORITE_STORY = "nc1vos"
        private const val AD_TRACE_REMOVE_FAVORITE_STORY = "8gyukw"
        private const val AD_TRACE_OPEN_STORY_FROM_FAVORITE_PAGE = "d9891p"
        private const val AD_TRACE_OPEN_FAVE_PAGE = "nr8ufd"
        private const val AD_TRACE_OPEN_LOGIN_FROM_CLICK_ON_FAVE_PAGE = "qjd3ag"
        private const val AD_TRACE_GUEST_OPEN_LOGIN_PAGE_FROM_STORY = "krb787"
        private const val AD_TRACE_GUEST_CLICK_ON_STORY = "lt3rll"
        private const val AD_TRACE_ARRIVE_END_LIST_OF_STORIES = "k7upm1"
        private const val AD_TRACE_SELECT_CATEGORY = "bd01lq"

        private const val AD_TRACE_OPEN_DOWNLOAD_PAGE = "6ctqqf"
        private const val AD_TRACE_START_DOWNLOAD = "suhr99"
        private const val AD_TRACE_PLAY_DOWNLOADED_STORY = "00fdb2"
        private const val AD_TRACE_DELETE_DOWNLOADED_STORY = "0for0g"
        private const val AD_TRACE_DOWNLOAD_DONE = "6tl0j2"
        private const val AD_TRACE_DOWNLOAD_ERROR = "lbj9l8"
        private const val AD_TRACE_FREE_DOWNLOAD_LIMIT_REACHED = "bkjw0u"
        private const val AD_TRACE_STORY_SLIDER_CHANGED_BY_USER = "nqlk0c"
    }

    fun loginAsDependentUser() {
        Logger.d(ANALYTICS_EVENTS, " :loginAsDependentUser()")
        sendFirebaseEvent(FIREBASE_LOGIN_DEPENDENT_USER)
        sendAdTraceEvent(AD_TRACE_LOGIN_DEPENDENT_USER)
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

    fun openStoryAsGuestClicked(remainingFreeStory: Int, entityId: Long, title: String) {
        Logger.d(
            ANALYTICS_EVENTS,
            " :openStoryAsGuestClicked(), remainingFreeStory :$remainingFreeStory , title :$title"
        )
        val bundle = Bundle().apply {
            putInt(FirebaseAnalytics.Param.NUMBER_OF_ROOMS, remainingFreeStory)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_LOGIN_REASON_OPEN_STORY_AS_GUEST, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.NUMBER_OF_ROOMS] = remainingFreeStory.toString()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_LOGIN_REASON_OPEN_STORY_AS_GUEST, hashMap)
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

    fun clickOnSuggestedStoryInPlayer(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :clickOnSuggestedStoryInPlayer(), title :$title")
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

    fun openSuggestedStoryFromSearchPage(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openSuggestedStoryFromSearchPage(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_OPEN_SUGGESTED_STORY_FROM_SEARCH_PAGE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_OPEN_SUGGESTED_STORY_FROM_SEARCH_PAGE, hashMap)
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


    fun arriveEndOfStoriesListEvent(category: String) {
        Logger.d(ANALYTICS_EVENTS, " :arriveEndOfStoriesListEvent(), category :$category")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, category)
        }
        sendFirebaseEvent(FIREBASE_ARRIVE_END_LIST_OF_STORIES, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = category
        sendAdTraceEvent(AD_TRACE_ARRIVE_END_LIST_OF_STORIES, hashMap)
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

    fun guestClickOnStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :guestClickOnStory(), title :$title")

        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_GUEST_CLICK_ON_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_GUEST_CLICK_ON_STORY, hashMap)
    }

    fun openFavePage() {
        Logger.d(ANALYTICS_EVENTS, " :openFavePage()")
        sendFirebaseEvent(FIREBASE_OPEN_FAVE_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_FAVE_PAGE)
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

    fun openStoryFromFavoritePage(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openStoryFromFavoritePage(), title :$title")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
        }
        sendFirebaseEvent(FIREBASE_OPEN_STORY_FROM_FAVORITE_PAGE, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()

        sendAdTraceEvent(AD_TRACE_OPEN_STORY_FROM_FAVORITE_PAGE, hashMap)
    }

    fun clickOnMuteUnMuteButtonEvent() {
        Logger.d(ANALYTICS_EVENTS, " :clickOnMuteUnMuteButtonEvent()")
        sendFirebaseEvent(FIREBASE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON)
        sendAdTraceEvent(AD_TRACE_CLICK_ON_MUTE_UN_MUTE_SOUND_BUTTON)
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

    fun searchStoryErrorEvent(searchWord: String, error: String, searchType : SearchType) {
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

    fun searchStoryResultEvent(searchWord: String, foundStoriesCount: Int, searchType : SearchType) {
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

    fun playStoryFromSearchPageEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :openStoryFromSearchPageEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY_FROM_SEARCH, bundle)


        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_PLAY_STORY_FROM_SEARCH, hashMap)
    }

    fun playStoryPerSSOIDEvent(ssoId: String, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playStoryPerSSOIDEvent(), title :$title,  ssoId: $ssoId")
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.CAMPAIGN, ssoId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_STORY_PER_SSO_ID, bundle)


        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.CAMPAIGN] = ssoId
        sendAdTraceEvent(AD_TRACE_PLAY_STORY_PER_SSO_ID, hashMap)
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

    fun openDownloadPageEvent() {
        Logger.d(ANALYTICS_EVENTS, " :openDownloadPageEvent()")
        sendFirebaseEvent(FIREBASE_OPEN_DOWNLOAD_PAGE)
        sendAdTraceEvent(AD_TRACE_OPEN_DOWNLOAD_PAGE)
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

    fun playDownloadStoryEvent(entityId: Long, title: String) {
        Logger.d(ANALYTICS_EVENTS, " :playDownloadStoryEvent(), title :$title")
        val bundle = Bundle().apply {
            putLong(FirebaseAnalytics.Param.ITEM_ID, entityId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, title)
        }
        sendFirebaseEvent(FIREBASE_PLAY_DOWNLOADED_STORY, bundle)

        val hashMap = HashMap<String, String>()
        hashMap[FirebaseAnalytics.Param.ITEM_NAME] = title
        hashMap[FirebaseAnalytics.Param.ITEM_ID] = entityId.toString()
        sendAdTraceEvent(AD_TRACE_PLAY_DOWNLOADED_STORY, hashMap)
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

    enum class DetailsPlace(val place: String) {
        MAIN_POP_UP("Main Activity Pop Up"),
        DETAILS_ACTIVITY("Details Activity")
    }

    enum class SearchType(val searchType: String) {
        SEARCH_TYPE_VOICE("search type voice"),
        SEARCH_TYPE_TEXT("search type text"),
    }
}