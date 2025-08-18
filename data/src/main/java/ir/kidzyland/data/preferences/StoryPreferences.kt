package ir.kidzyland.data.preferences

import android.content.SharedPreferences
import android.text.TextUtils
import javax.inject.Inject

class StoryPreferences @Inject constructor(private val sharedPreferences: SharedPreferences) {

    companion object {
        private const val PREF_KEY_ID = "Pref_key_id"
        private const val PREF_USER_TOKEN = "Pref_user_token"
        private const val PREF_REFRESH_TOKEN = "Pref_refresh_token"
        private const val PREF_PARENT_ID_TOKEN = "Pref_parent_id_token"
        private const val PREF_PARENT_REFRESH_TOKEN = "Pref_parent_refresh_token"

        private const val PREF_TOKEN_EXPIRE_TIME = "Pref_token_expire_time"

        //save logged in user data
        private const val PREF_LOGGED_IN_USERNAME = "Pref_logged_in_username"
        private const val PREF_LOGGED_IN_MOBILE_NUMBER = "Pref_logged_in_mobile_number"

        //check for update
        private const val PREF_CHECKED_UPDATE_ONCE = "Pref_check_update_once"

        //check for music is mute
        private const val PREF_IS_BACKGROUND_MUSIC_MUTE = "Pref_is_Background_music_Mute"

        //nightMode
        private const val PREF_NIGHT_MODE = "night_mode"
        private const val PREF_START_DAY = "start_day"
        private const val PREF_END_DAY = "end_day"

        //guest play story count
        private const val PREF_ADVERTISING_ID = "advertising_id"
        private const val GUST_PLAYED_STORY_COUNT = "gust_Played_Story_Count"
        private const val GUST_PLAY_STORY_LIMIT_COUNT = "gust_Play_Story_limit_Count"

        //check for on boarding Page
        private const val ON_BOARDING_PAGE_HAS_SHOWN = "on_boarding_page_has_shown"

        //free download limit count
        private const val PREF_FREE_DOWNLOAD_LIMIT_COUNT = "Pref_free_download_limit_count"

        //user changed slider waiting timer count
        private const val PREF_USER_CHANGED_SLIDER_WAITING_TIMER_COUNT =
            "Pref_user_changed_slider_waiting_timer_count"

        //promote updating metaData
        private const val PREF_UPDATE_AGE_COUNTER = "Pref_update_age_counter"

        //saved firebase token
        private const val PREF_FIREBASE_TOKEN = "Pref_firebase_token"

        // rate in market
        private const val PREF_MARKET_RATE_COUNTER = "Pref_rate_counter"
        private const val PREF_MARKET_RATE_TIMER = "Pref_rate_timer"
        private const val PREF_MARKET_RATE_ONCE = "Pref_rate_once"

        private val expireTolerance = 60 * 1000 // 1 min
    }

    private inline fun SharedPreferences.edit(operation: (SharedPreferences.Editor) -> Unit) {
        val editor = edit()
        operation(editor)
        editor.apply()
    }


    /**
     * Authentication
     */
    var keyId: String?
        get() = sharedPreferences.getString(PREF_KEY_ID, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_KEY_ID, value)
        }

    var userToken: String?
        get() = sharedPreferences.getString(PREF_USER_TOKEN, null)
        private set(value) = sharedPreferences.edit {
            it.putString(PREF_USER_TOKEN, value)
        }

    var refreshToken: String?
        get() = sharedPreferences.getString(PREF_REFRESH_TOKEN, null)
        private set(value) = sharedPreferences.edit {
            it.putString(PREF_REFRESH_TOKEN, value)
        }

    var parentIdToken: String?
        get() = sharedPreferences.getString(PREF_PARENT_ID_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_PARENT_ID_TOKEN, value)
        }

    var parentRefreshToken: String?
        get() = sharedPreferences.getString(PREF_PARENT_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_PARENT_REFRESH_TOKEN, value)
        }

    private var tokenExpireTimeStamp: Long
        get() = sharedPreferences.getLong(PREF_TOKEN_EXPIRE_TIME, 0)
        private set(value) = sharedPreferences.edit {
            it.putLong(PREF_TOKEN_EXPIRE_TIME, value)
        }

    fun updateToken(userToken: String?, refreshToken: String?) {
        this.userToken = userToken
        this.refreshToken = refreshToken
    }


    fun isUserLoggedIn(): Boolean {
        return !TextUtils.isEmpty(userToken)
    }

    /**
     * Saved logged in data
     */

    var loggedInUsername: String?
        get() = sharedPreferences.getString(PREF_LOGGED_IN_USERNAME, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_LOGGED_IN_USERNAME, value)
        }

    var loggedInMobileNumber: String?
        get() = sharedPreferences.getString(PREF_LOGGED_IN_MOBILE_NUMBER, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_LOGGED_IN_MOBILE_NUMBER, value)
        }


    /**
     * Market rating
     */
    var marketRatingCounter: Int
        get() = sharedPreferences.getInt(PREF_MARKET_RATE_COUNTER, 0)
        set(value) = sharedPreferences.edit {
            it.putInt(PREF_MARKET_RATE_COUNTER, value)
        }

    var marketRatingTimer: Long
        get() = sharedPreferences.getLong(PREF_MARKET_RATE_TIMER, 0L)
        set(value) = sharedPreferences.edit {
            it.putLong(PREF_MARKET_RATE_TIMER, System.currentTimeMillis() + value * 1000)
        }

    var marketRateOnce: Boolean
        get() = sharedPreferences.getBoolean(PREF_MARKET_RATE_ONCE, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_MARKET_RATE_ONCE, value)
        }


    /**
     * Promote update age
     */
    var updateAgeCounter: Int
        get() = sharedPreferences.getInt(PREF_UPDATE_AGE_COUNTER, 0)
        set(value) = sharedPreferences.edit {
            it.putInt(PREF_UPDATE_AGE_COUNTER, value)
        }

    /**
     * free download limit count
     */
    var freeDownloadLimitCount: Int
        get() = sharedPreferences.getInt(PREF_FREE_DOWNLOAD_LIMIT_COUNT, 5)
        set(value) = sharedPreferences.edit {
            it.putInt(PREF_FREE_DOWNLOAD_LIMIT_COUNT, value)
        }

    /**
     * user changed slider waiting timer count in SingleStoryActivity
     */
    var userChangedSliderWaitingTimerCount: Int
        get() = sharedPreferences.getInt(PREF_USER_CHANGED_SLIDER_WAITING_TIMER_COUNT, 10)
        set(value) = sharedPreferences.edit {
            it.putInt(PREF_USER_CHANGED_SLIDER_WAITING_TIMER_COUNT, value)
        }

    /**
     * Firebase
     */

    var firebaseToken: String?
        get() = sharedPreferences.getString(PREF_FIREBASE_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_FIREBASE_TOKEN, value)
        }


    /**
     * nightMode
     */

    var nightMode: String?
        get() = sharedPreferences.getString(PREF_NIGHT_MODE, "AUTO")
        set(value) = sharedPreferences.edit {
            it.putString(PREF_NIGHT_MODE, value)
        }
    var startDay: String?
        get() = sharedPreferences.getString(PREF_START_DAY, "08:00")
        set(value) = sharedPreferences.edit {
            it.putString(PREF_START_DAY, value)
        }
    var endDay: String?
        get() = sharedPreferences.getString(PREF_END_DAY, "20:00")
        set(value) = sharedPreferences.edit {
            it.putString(PREF_END_DAY, value)
        }


    /**
     * Update
     */
    var onBoardingPageHasShown: Boolean
        get() = sharedPreferences.getBoolean(ON_BOARDING_PAGE_HAS_SHOWN, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(ON_BOARDING_PAGE_HAS_SHOWN, value)
        }

    /**
     * onBoarding
     */
    var updateCheckedOnce: Boolean
        get() = sharedPreferences.getBoolean(PREF_CHECKED_UPDATE_ONCE, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_CHECKED_UPDATE_ONCE, value)
        }

    /**
     * backgroundMusic
     */
    var isBackgroundMusicMute: Boolean
        get() = sharedPreferences.getBoolean(PREF_IS_BACKGROUND_MUSIC_MUTE, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_IS_BACKGROUND_MUSIC_MUTE, value)
        }

    /**
     * guest play limit
     */
    var advertisingId: String?
        get() = sharedPreferences.getString(PREF_ADVERTISING_ID, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_ADVERTISING_ID, value)
        }

    var gustPlayedStoryCount: Int
        get() = sharedPreferences.getInt(GUST_PLAYED_STORY_COUNT, 0)
        set(value) = sharedPreferences.edit {
            it.putInt(GUST_PLAYED_STORY_COUNT, value)
        }

    var gustPlayLimitCount: Int
        get() = sharedPreferences.getInt(GUST_PLAY_STORY_LIMIT_COUNT, 0)
        set(value) = sharedPreferences.edit {
            it.putInt(GUST_PLAY_STORY_LIMIT_COUNT, value)
        }

    fun getGustPlayRemainCount(): Int {
        return if ((gustPlayLimitCount - gustPlayedStoryCount) > 0) gustPlayLimitCount - gustPlayedStoryCount else 0
    }

    fun clearAll() {
        sharedPreferences.edit().apply {
            remove(PREF_KEY_ID)
            remove(PREF_USER_TOKEN)
            remove(PREF_REFRESH_TOKEN)
            remove(PREF_PARENT_ID_TOKEN)
            remove(PREF_PARENT_REFRESH_TOKEN)
            remove(PREF_TOKEN_EXPIRE_TIME)
            remove(PREF_CHECKED_UPDATE_ONCE)
            remove(PREF_FIREBASE_TOKEN)
            remove(PREF_FREE_DOWNLOAD_LIMIT_COUNT)
        }.apply()
    }

    fun isTokenExpired(): Boolean {
        return tokenExpireTimeStamp - expireTolerance < System.currentTimeMillis()
    }
}