package ir.vidzy.data.preferences

import android.content.SharedPreferences
import ir.vidzy.data.BuildConfig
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

        // token expiration interval time
        private const val EXPIRE_TIME_INTERVAL = 870

        // save logged in user data
        private const val PREF_USER_SSO_ID = "Pref_user_sso_id"
        private const val PREF_DEFAULT_VIDEO_QUALITY = "Pref_default_video_quality"

        // check for update
        private const val PREF_SUBSCRIPTION_TIME_ENDS = "Pref_subscription_time_ends"
        private const val PREF_SUBSCRIPTION_STATUS = "Pref_subscription_status"
        private const val PREF_SUBSCRIPTION_NAME = "Pref_subscription_name"
        private const val PREF_FORCE_LOG_OUT_ID = "Pref_force_log_out_id"
        private const val PREF_SHOW_ACTIVE_ZYPOD_SUBSCRIPTION_DIALOG =
            "Pref_show_active_zypod_subscription_dialog"

        // app
        private const val PREF_WATCH_TIME_FILM = "Pref_watch_time_film"

        // Rate
        private const val PREF_REMEMBER_ME_DATE_RATE = "Pref_remember_me_date_rate"
        private const val PREF_DONT_SHOW_DATE_RATE = "Pref_dont_show_date_rate"

        // setting
        private const val PREF_USAGE_TIMER_USED = "Pref_usage_timer_used"
        private const val PREF_USAGE_TIMER_WHOLE = "Pref_usage_timer_whole"
        private const val PREF_USAGE_TIMER_LAST_SAVE_DATE = "Pref_usage_timer_last_save_date"

        // subscription
        private const val PREF_SUBSCRIPTION_VOUCHER = "Pref_subscription_voucher"

        // background music
        private const val PREF_BACKGROUND_MUSIC_STATE = "Pref_background_music_state"

        // support number
        private const val PREF_SUPPORT_NUMBER = "Pref_support_number"

        // developer settings
        private const val PREF_SAVED_REFRESH_TOKENS = "Pref_saved_refresh_tokens"
    }

    private inline fun SharedPreferences.edit(operation: (SharedPreferences.Editor) -> Unit) {
        val editor = edit()
        operation(editor)
        editor.apply()
    }

    /** Authentication */
    var keyId: String?
        get() = sharedPreferences.getString(PREF_KEY_ID, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_KEY_ID, value) }

    var parentIdToken: String?
        get() = sharedPreferences.getString(PREF_ID_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_ID_TOKEN, value) }

    var parentRefreshToken: String?
        get() = sharedPreferences.getString(PREF_PARENT_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_PARENT_REFRESH_TOKEN, value) }

    var userToken: String?
        get() = sharedPreferences.getString(PREF_USER_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_USER_TOKEN, value) }

    var refreshToken: String?
        get() = sharedPreferences.getString(PREF_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_REFRESH_TOKEN, value) }

    var tokenExpireTimeStamp: Long
        get() = sharedPreferences.getLong(PREF_TOKEN_EXPIRE_TIME, 0)
        private set(value) = sharedPreferences.edit { it.putLong(PREF_TOKEN_EXPIRE_TIME, value) }

    fun updateTokenTime() {
        tokenExpireTimeStamp = System.currentTimeMillis() + EXPIRE_TIME_INTERVAL * 1000
    }

    fun isTokenExpired(): Boolean =
        tokenExpireTimeStamp - TOKEN_EXPIRE_TOLERANCE < System.currentTimeMillis()

    fun isUserLoggedIn(): Boolean = !userToken.isNullOrEmpty()

    fun userNotLoggedIn(): Boolean = !isUserLoggedIn()

    /** Save logged in data */
    var userSsoId: Long?
        get() = sharedPreferences.getLong(PREF_USER_SSO_ID, -1)
        set(value) = sharedPreferences.edit { it.putLong(PREF_USER_SSO_ID, value!!) }

    /** Save last seen video state */
    var defaultVideoQuality: String
        get() =
            sharedPreferences.getString(PREF_DEFAULT_VIDEO_QUALITY, BuildConfig.DEFAULT_QUALITY)
                ?: run { BuildConfig.DEFAULT_QUALITY }
        set(value) = sharedPreferences.edit { it.putString(PREF_DEFAULT_VIDEO_QUALITY, value) }

    /** Save subscription seconds left */
    var subscriptionTimeEnds: Long
        get() = sharedPreferences.getLong(PREF_SUBSCRIPTION_TIME_ENDS, 0)
        set(value) =
            sharedPreferences.edit {
                it.putLong(PREF_SUBSCRIPTION_TIME_ENDS, System.currentTimeMillis() + value)
            }

    var subscriptionStatus: String
        get() = sharedPreferences.getString(PREF_SUBSCRIPTION_STATUS, "") ?: kotlin.run { "" }
        set(value) = sharedPreferences.edit { it.putString(PREF_SUBSCRIPTION_STATUS, value) }

    var subscriptionName: String
        get() = sharedPreferences.getString(PREF_SUBSCRIPTION_NAME, "") ?: kotlin.run { "" }
        set(value) = sharedPreferences.edit { it.putString(PREF_SUBSCRIPTION_NAME, value) }

    fun subscriptionIsConfirm(): Boolean = subscriptionStatus == "SUBSCRIPTION_CONFIRM"

    var voucherHash: String?
        get() = sharedPreferences.getString(PREF_SUBSCRIPTION_VOUCHER, "")
        set(value) = sharedPreferences.edit { it.putString(PREF_SUBSCRIPTION_VOUCHER, value) }

    var zypodSubscriptionDialogSkipped: Boolean
        get() = sharedPreferences.getBoolean(PREF_SHOW_ACTIVE_ZYPOD_SUBSCRIPTION_DIALOG, false)
        set(value) =
            sharedPreferences.edit {
                it.putBoolean(PREF_SHOW_ACTIVE_ZYPOD_SUBSCRIPTION_DIALOG, value)
            }

    var forceLogoutId: Long
        get() = sharedPreferences.getLong(PREF_FORCE_LOG_OUT_ID, 0)
        set(value) = sharedPreferences.edit { it.putLong(PREF_FORCE_LOG_OUT_ID, value) }

    /** App */
    var allowedWatchTimeFilm: String?
        get() = sharedPreferences.getString(PREF_WATCH_TIME_FILM, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_WATCH_TIME_FILM, value) }

    /** Background Music */
    var backgroundMusicState: Boolean
        get() = sharedPreferences.getBoolean(PREF_BACKGROUND_MUSIC_STATE, true)
        set(value) = sharedPreferences.edit { it.putBoolean(PREF_BACKGROUND_MUSIC_STATE, value) }

    /** Rate parameters */
    var rememberMeDateRate: Long
        get() = sharedPreferences.getLong(PREF_REMEMBER_ME_DATE_RATE, 0)
        set(value) = sharedPreferences.edit { it.putLong(PREF_REMEMBER_ME_DATE_RATE, value) }

    var dontShowDateRate: Long
        get() = sharedPreferences.getLong(PREF_DONT_SHOW_DATE_RATE, 0)
        set(value) = sharedPreferences.edit { it.putLong(PREF_DONT_SHOW_DATE_RATE, value) }

    var supportNumber: String?
        get() = sharedPreferences.getString(PREF_SUPPORT_NUMBER, "0921")
        set(value) = sharedPreferences.edit { it.putString(PREF_SUPPORT_NUMBER, value) }

    /** developer settings */
    var savedRefreshTokens: String?
        get() = sharedPreferences.getString(PREF_SAVED_REFRESH_TOKENS, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_SAVED_REFRESH_TOKENS, value) }

    /** setting */
    var usedUsageTime: Long
        get() = sharedPreferences.getLong(PREF_USAGE_TIMER_USED, 0)
        set(value) = sharedPreferences.edit { it.putLong(PREF_USAGE_TIMER_USED, value) }

    var wholeUsageTime: Long
        get() = sharedPreferences.getLong(PREF_USAGE_TIMER_WHOLE, 0)
        set(value) = sharedPreferences.edit { it.putLong(PREF_USAGE_TIMER_WHOLE, value) }

    var lastSaveUsageTimeDate: Long
        get() = sharedPreferences.getLong(PREF_USAGE_TIMER_LAST_SAVE_DATE, 0)
        set(value) = sharedPreferences.edit { it.putLong(PREF_USAGE_TIMER_LAST_SAVE_DATE, value) }

    /** Clear preferences */
    fun clearAll() {
        // because we don't want clear logged in data after logout!
        sharedPreferences
            .edit()
            .apply {
                remove(PREF_USER_TOKEN)
                remove(PREF_REFRESH_TOKEN)
                remove(PREF_SUBSCRIPTION_TIME_ENDS)
                remove(PREF_USER_SSO_ID)
                remove(PREF_USAGE_TIMER_LAST_SAVE_DATE)
                remove(PREF_PARENT_REFRESH_TOKEN)
                remove(PREF_ID_TOKEN)
            }
            .apply()
    }
}
