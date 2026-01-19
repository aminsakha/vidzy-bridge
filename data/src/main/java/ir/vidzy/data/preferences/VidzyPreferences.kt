package ir.vidzy.data.preferences

import android.content.SharedPreferences
import android.text.TextUtils
import android.util.Log
import ir.vidzy.data.runtime.RuntimeConfig
import javax.inject.Inject

class VidzyPreferences @Inject constructor(private val sharedPreferences: SharedPreferences) {

    companion object {
        private const val TOKEN_EXPIRE_TOLERANCE = 60 * 1000 // 1 min

        private const val PREF_KEY_ID = "Pref_key_id"
        private const val PREF_USER_TOKEN = "Pref_user_token"
        private const val PREF_ID_TOKEN = "Pref_id_token"
        private const val PREF_PARENT_REFRESH_TOKEN = "Pref_parent_refresh_token"
        private const val PREF_REFRESH_TOKEN = "Pref_refresh_token"
        private const val PREF_TOKEN_EXPIRE_TIME = "Pref_token_expire_time"
        private const val PREF_CONFIRM_OTP_FOR_PARENT_RESPONSE =
            "Pref_confirm_otp_for_parent_response"

        // token expiration interval time
        private const val EXPIRE_TIME_INTERVAL = 870

        //save logged in user data
        private const val PREF_LOGGED_IN_USERNAME = "Pref_logged_in_username"
        private const val PREF_USER_MOBILE_NUMBER = "Pref_user_mobile_number"
        private const val PREF_USER_SSO_ID = "Pref_user_sso_id"
        private const val PREF_LAST_SEEN_VIDEO = "Pref_last_seen_video"
        private const val PREF_DEFAULT_VIDEO_QUALITY = "Pref_default_video_quality"

        //check for update
        private const val PREF_CHECKED_UPDATE_ONCE = "Pref_check_update_once"

        private const val PREF_SUBSCRIPTION_TIME_ENDS = "Pref_subscription_time_ends"

        private const val PREF_SUBSCRIPTION_PERCENTAGE = "Pref_subscription_percentage"

        private const val PREF_SUBSCRIPTION_STATUS = "Pref_subscription_status"

        private const val PREF_SUBSCRIPTION_NAME = "Pref_subscription_name"

        private const val PREF_LAST_SEEN_PROMOTION = "Pref_last_seen_promotion"

        private const val PREF_BACKGROUND_SOUND_ALLOWED = "Pref_background_sound_allowed"

        private const val PREF_FORCE_LOG_OUT_ID = "Pref_force_log_out_id"

        // app
        private const val PREF_APP_VERSION = "Pref_app_version"
        private const val PREF_VERSION_NAME = "Pref_version_name"
        private const val PREF_EPISODE_NUMBER = "Pref_episode_number"
        private const val PREF_WATCH_TIME_FILM = "Pref_watch_time_film"
        private const val PREF_WATCH_TIME_FILM_INTERVAL = "Pref_watch_time_film_interval"

        // Rate
        private const val PREF_REMEMBER_ME_DATE_RATE = "Pref_remember_me_date_rate"
        private const val PREF_DONT_SHOW_DATE_RATE = "Pref_dont_show_date_rate"

        // setting
        private const val PREF_PARENT_PASSWORD = "Pref_parent_password"
        private const val PREF_USAGE_TIMER_STATE = "Pref_usage_timer_state"
        private const val PREF_USAGE_TIMER_USED = "Pref_usage_timer_used"
        private const val PREF_USAGE_TIMER_WHOLE = "Pref_usage_timer_whole"
        private const val PREF_USAGE_TIMER_LAST_SAVE_DATE = "Pref_usage_timer_last_save_date"
        private const val PREF_FIRST_TIME_GET_PARENT_SETTING = "Pref_first_time_get_patent_setting"
        private const val PREF_CLICK_ON_SETTING_ICON = "Pref_click_on_setting_icon"

        //zypod collaboration
        private const val PREF_NEED_FAMILY_CHECK_ZYPOD_COLLABORATION =
            "Pref_need_family_check_zypod_collaboration"
        private const val PREF_LAST_TIME_FAMILY_CHECK_ZYPOD_COLLABORATION =
            "Pref_last_time_family_check_zypod_collaboration"


        // subscription
        private const val PREF_SUBSCRIPTION_VOUCHER = "Pref_subscription_voucher"
        private const val PREF_USAGE_SUBSCRIPTION_STATUS = "Pref_usage_subscription_status"

        // background music
        private const val PREF_BACKGROUND_MUSIC_STATE = "Pref_background_music_state"

        //support number
        private const val PREF_SUPPORT_NUMBER = "Pref_support_number"

        // progressive downloader files
        private const val PREF_PROGRESSIVE_DOWNLOADER = "Pref_progressive_downloader"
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

    var parentIdToken: String?
        get() = sharedPreferences.getString(PREF_ID_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_ID_TOKEN, value)
        }

    var parentRefreshToken: String?
        get() = sharedPreferences.getString(PREF_PARENT_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_PARENT_REFRESH_TOKEN, value)
        }

    var userToken: String?
        get() = sharedPreferences.getString(PREF_USER_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_USER_TOKEN, value)
        }

    var refreshToken: String?
        get() = sharedPreferences.getString(PREF_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_REFRESH_TOKEN, value)
        }


    var tokenExpireTimeStamp: Long
        get() = sharedPreferences.getLong(PREF_TOKEN_EXPIRE_TIME, 0)
        private set(value) = sharedPreferences.edit {
            it.putLong(PREF_TOKEN_EXPIRE_TIME, value)
        }

    var confirmOtpForParentResponse: String?
        get() = sharedPreferences.getString(PREF_CONFIRM_OTP_FOR_PARENT_RESPONSE, null)
        set(value) = sharedPreferences.edit().putString(PREF_CONFIRM_OTP_FOR_PARENT_RESPONSE, value)
            .apply()


    fun updateTokenTime() {
        tokenExpireTimeStamp = System.currentTimeMillis() + EXPIRE_TIME_INTERVAL * 1000
    }

    fun isTokenExpired(): Boolean =
        tokenExpireTimeStamp - TOKEN_EXPIRE_TOLERANCE < System.currentTimeMillis()


    fun isUserLoggedIn(): Boolean {
        Log.d("saveUserTokens", "isUserLoggedIn: $userToken ")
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

    var userPhoneNumber: String?
        get() = sharedPreferences.getString(PREF_USER_MOBILE_NUMBER, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_USER_MOBILE_NUMBER, value)
        }

    var userSsoId: Long?
        get() = sharedPreferences.getLong(PREF_USER_SSO_ID, -1)
        set(value) = sharedPreferences.edit {
            it.putLong(PREF_USER_SSO_ID, value!!)
        }

    /**
     * Save last seen video state
     */

    var lastSeenVideo: String?
        get() = sharedPreferences.getString(PREF_LAST_SEEN_VIDEO, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_LAST_SEEN_VIDEO, value) }

    var defaultVideoQuality: String
        get() = sharedPreferences.getString(PREF_DEFAULT_VIDEO_QUALITY, RuntimeConfig.defaultVideoQuality)
            ?: run { RuntimeConfig.defaultVideoQuality }
        set(value) = sharedPreferences.edit {
            it.putString(PREF_DEFAULT_VIDEO_QUALITY, value)
        }

    /**
     * Save subscription seconds left
     */

    var subscriptionTimeEnds: Long
        get() = sharedPreferences.getLong(PREF_SUBSCRIPTION_TIME_ENDS, 0)
        set(value) = sharedPreferences.edit {
            it.putLong(
                PREF_SUBSCRIPTION_TIME_ENDS,
                System.currentTimeMillis() + value
            )
        }

    var subscriptionStatus: String
        get() = sharedPreferences.getString(PREF_SUBSCRIPTION_STATUS, "") ?: kotlin.run { "" }
        set(value) = sharedPreferences.edit {
            it.putString(
                PREF_SUBSCRIPTION_STATUS,
                value
            )
        }

    var subscriptionName: String
        get() = sharedPreferences.getString(PREF_SUBSCRIPTION_NAME, "") ?: kotlin.run { "" }
        set(value) = sharedPreferences.edit {
            it.putString(
                PREF_SUBSCRIPTION_NAME,
                value
            )
        }

    var usedSubscriptionPercentage: Int
        get() = sharedPreferences.getInt(PREF_SUBSCRIPTION_PERCENTAGE, 0)
        set(value) = sharedPreferences.edit {
            it.putInt(
                PREF_SUBSCRIPTION_PERCENTAGE,
                value
            )
        }


    fun subscriptionIsConfirm(): Boolean {
        return subscriptionStatus == "SUBSCRIPTION_CONFIRM"
    }


    var voucherHash: String?
        get() = sharedPreferences.getString(PREF_SUBSCRIPTION_VOUCHER, "")
        set(value) = sharedPreferences.edit {
            it.putString(
                PREF_SUBSCRIPTION_VOUCHER,
                value
            )
        }

    /**
     * user usage subscription status
     */
    var userEndSubscriptionDialogShowed: Boolean
        get() = sharedPreferences.getBoolean(PREF_USAGE_SUBSCRIPTION_STATUS, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_USAGE_SUBSCRIPTION_STATUS, value)
        }

    /**
     * Update
     */
    var updateCheckedOnce: Boolean
        get() = sharedPreferences.getBoolean(PREF_CHECKED_UPDATE_ONCE, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_CHECKED_UPDATE_ONCE, value)
        }

    var forceLogoutId: Long
        get() = sharedPreferences.getLong(PREF_FORCE_LOG_OUT_ID, 0)
        set(value) = sharedPreferences.edit {
            it.putLong(
                PREF_FORCE_LOG_OUT_ID,
                value
            )
        }

    /**
     * App
     */
    var appVersion: Int?
        get() = sharedPreferences.getInt(PREF_APP_VERSION, -1)
        set(value) = sharedPreferences.edit {
            it.putInt(PREF_APP_VERSION, value!!)
        }

    var versionName: String?
        get() = sharedPreferences.getString(PREF_VERSION_NAME, null)
        set(value) = sharedPreferences.edit {
            it.putString(
                PREF_VERSION_NAME,
                value
            )
        }

    var allowedEpisodeNumber: String?
        get() = sharedPreferences.getString(PREF_EPISODE_NUMBER, null)
        set(value) = sharedPreferences.edit {
            it.putString(
                PREF_EPISODE_NUMBER,
                value
            )
        }

    var allowedWatchTimeFilm: String?
        get() = sharedPreferences.getString(PREF_WATCH_TIME_FILM, null)
        set(value) = sharedPreferences.edit {
            it.putString(
                PREF_WATCH_TIME_FILM,
                value
            )
        }

    var howMuchMinutesShouldFilmWatchTimeToBeSentToBackend: Long
        get() = sharedPreferences.getLong(PREF_WATCH_TIME_FILM_INTERVAL, 3)
        set(value) = sharedPreferences.edit {
            it.putLong(
                PREF_WATCH_TIME_FILM_INTERVAL,
                value
            )
        }


    /**
     * Promotion
     */
    var lastSeenPromotion: String?
        get() = sharedPreferences.getString(PREF_LAST_SEEN_PROMOTION, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_LAST_SEEN_PROMOTION, value)
        }

    /**
     * Sound
     */
    var backgroundSoundAllowed: Boolean
        get() = sharedPreferences.getBoolean(PREF_BACKGROUND_SOUND_ALLOWED, true)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_BACKGROUND_SOUND_ALLOWED, value)
        }

    /**
     * Background Music
     */
    var backgroundMusicState: Boolean
        get() = sharedPreferences.getBoolean(PREF_BACKGROUND_MUSIC_STATE, true)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_BACKGROUND_MUSIC_STATE, value)
        }

    /**
     * Rate parameters
     */
    var rememberMeDateRate: Long
        get() = sharedPreferences.getLong(PREF_REMEMBER_ME_DATE_RATE, 0)
        set(value) = sharedPreferences.edit {
            it.putLong(
                PREF_REMEMBER_ME_DATE_RATE,
                value
            )
        }

    var dontShowDateRate: Long
        get() = sharedPreferences.getLong(PREF_DONT_SHOW_DATE_RATE, 0)
        set(value) = sharedPreferences.edit {
            it.putLong(
                PREF_DONT_SHOW_DATE_RATE,
                value
            )
        }

    var supportNumber: String?
        get() = sharedPreferences.getString(PREF_SUPPORT_NUMBER, "0921")
        set(value) = sharedPreferences.edit {
            it.putString(PREF_SUPPORT_NUMBER, value)
        }

    /**
     * progressive downloader
     */

    var isDeletedProgressiveDownloaderFiles: Boolean
        get() = sharedPreferences.getBoolean(PREF_PROGRESSIVE_DOWNLOADER, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_PROGRESSIVE_DOWNLOADER, value)
        }


    /**
     * setting
     */

    var parentPassword: String?
        get() = sharedPreferences.getString(PREF_PARENT_PASSWORD, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_PARENT_PASSWORD, value)
        }

    var usageTimerIsActive: Boolean
        get() = sharedPreferences.getBoolean(PREF_USAGE_TIMER_STATE, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_USAGE_TIMER_STATE, value)
        }

    var firstTimeIsGotParentSetting: Boolean
        get() = sharedPreferences.getBoolean(PREF_FIRST_TIME_GET_PARENT_SETTING, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_FIRST_TIME_GET_PARENT_SETTING, value)
        }

    var settingIconIsClicked: Boolean
        get() = sharedPreferences.getBoolean(PREF_CLICK_ON_SETTING_ICON, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_CLICK_ON_SETTING_ICON, value)
        }


    var usedUsageTime: Long
        get() = sharedPreferences.getLong(PREF_USAGE_TIMER_USED, 0)
        set(value) = sharedPreferences.edit {
            it.putLong(PREF_USAGE_TIMER_USED, value)
        }

    var wholeUsageTime: Long
        get() = sharedPreferences.getLong(PREF_USAGE_TIMER_WHOLE, 0)
        set(value) = sharedPreferences.edit {
            it.putLong(PREF_USAGE_TIMER_WHOLE, value)
        }

    var lastSaveUsageTimeDate: Long
        get() = sharedPreferences.getLong(PREF_USAGE_TIMER_LAST_SAVE_DATE, 0)
        set(value) = sharedPreferences.edit {
            it.putLong(PREF_USAGE_TIMER_LAST_SAVE_DATE, value)
        }

    /**
     * zypod collaboration
     */

    var needFamilyCheckedForZypodCollaboration: Boolean
        get() = sharedPreferences.getBoolean(PREF_NEED_FAMILY_CHECK_ZYPOD_COLLABORATION, true)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_NEED_FAMILY_CHECK_ZYPOD_COLLABORATION, value)
        }

    var lastFamilyCheckTimeForZypodCollaboration: Long
        get() = sharedPreferences.getLong(
            PREF_LAST_TIME_FAMILY_CHECK_ZYPOD_COLLABORATION,
            System.currentTimeMillis()
        )
        set(value) = sharedPreferences.edit {
            it.putLong(PREF_LAST_TIME_FAMILY_CHECK_ZYPOD_COLLABORATION, value)
        }


    /**
     * Clear preferences
     */

    fun clearAll() {
        // because we don't want clear logged in data after logout!
        sharedPreferences.edit().apply {
            remove(PREF_USER_TOKEN)
            remove(PREF_REFRESH_TOKEN)
            remove(PREF_CHECKED_UPDATE_ONCE)
            remove(PREF_SUBSCRIPTION_TIME_ENDS)
            remove(PREF_SUBSCRIPTION_PERCENTAGE)
            remove(PREF_LAST_SEEN_PROMOTION)
            remove(PREF_USER_MOBILE_NUMBER)
            remove(PREF_USER_SSO_ID)
            remove(PREF_WATCH_TIME_FILM_INTERVAL)
            remove(PREF_PARENT_PASSWORD)
            remove(PREF_USAGE_TIMER_STATE)
            remove(PREF_USAGE_TIMER_LAST_SAVE_DATE)
            remove(PREF_FIRST_TIME_GET_PARENT_SETTING)
            remove(PREF_PARENT_REFRESH_TOKEN)
            remove(PREF_ID_TOKEN)
        }.apply()
    }

}
