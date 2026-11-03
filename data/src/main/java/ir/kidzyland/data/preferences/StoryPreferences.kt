package ir.kidzyland.data.preferences

import android.content.SharedPreferences

class StoryPreferences(private val sharedPreferences: SharedPreferences) {
    // This existing singleton keeps the offer process-scoped, including across Activity recreation.
    private var notificationPermissionOfferedThisSession = false

    companion object {
        private const val PREF_KEY_ID = "Pref_key_id"
        private const val PREF_USER_TOKEN = "Pref_user_token"
        private const val PREF_REFRESH_TOKEN = "Pref_refresh_token"
        private const val PREF_PARENT_ID_TOKEN = "Pref_parent_id_token"
        private const val PREF_PARENT_REFRESH_TOKEN = "Pref_parent_refresh_token"

        private const val PREF_TOKEN_EXPIRE_TIME = "Pref_token_expire_time"

        // check for music is mute
        private const val PREF_IS_BACKGROUND_MUSIC_MUTE = "Pref_is_Background_music_Mute"

        // nightMode
        private const val PREF_NIGHT_MODE = "night_mode"

        private const val PREF_SAVED_REFRESH_TOKENS = "Pref_saved_refresh_tokens"
        private const val PREF_NOTIFICATION_PERMISSION_DENIALS = "notification_permission_denials"

        private const val EXPIRE_TO_TOLERANCE = 60 * 1000 // 1 min

        // token expiration interval time
        private const val EXPIRE_TIME_INTERVAL = 870
    }

    var microphonePermissionRequested: Boolean
        get() = sharedPreferences.getBoolean("microphone_permission_requested", false)
        set(value) = sharedPreferences.edit { it.putBoolean("microphone_permission_requested", value) }

    /** Authentication */
    var keyId: String?
        get() = sharedPreferences.getString(PREF_KEY_ID, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_KEY_ID, value) }

    var userToken: String?
        get() = sharedPreferences.getString(PREF_USER_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_USER_TOKEN, value) }

    var refreshToken: String?
        get() = sharedPreferences.getString(PREF_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_REFRESH_TOKEN, value) }

    var parentIdToken: String?
        get() = sharedPreferences.getString(PREF_PARENT_ID_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_PARENT_ID_TOKEN, value) }

    var parentRefreshToken: String?
        get() = sharedPreferences.getString(PREF_PARENT_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_PARENT_REFRESH_TOKEN, value) }

    private var tokenExpireTimeStamp: Long
        get() = sharedPreferences.getLong(PREF_TOKEN_EXPIRE_TIME, 0)
        set(value) = sharedPreferences.edit { it.putLong(PREF_TOKEN_EXPIRE_TIME, value) }

    fun updateToken(userToken: String?, refreshToken: String?) {
        this.userToken = userToken
        this.refreshToken = refreshToken
        updateTokenTime()
    }

    fun isUserLoggedIn(): Boolean = !userToken.isNullOrEmpty()

    /** nightMode */
    var nightMode: String?
        get() = sharedPreferences.getString(PREF_NIGHT_MODE, "AUTO")
        set(value) = sharedPreferences.edit { it.putString(PREF_NIGHT_MODE, value) }

    var savedRefreshTokens: String?
        get() = sharedPreferences.getString(PREF_SAVED_REFRESH_TOKENS, null)
        set(value) = sharedPreferences.edit { it.putString(PREF_SAVED_REFRESH_TOKENS, value) }

    private var notificationPermissionDenials: Int
        get() = sharedPreferences.getInt(PREF_NOTIFICATION_PERMISSION_DENIALS, 0)
        set(value) = sharedPreferences.edit { it.putInt(PREF_NOTIFICATION_PERMISSION_DENIALS, value) }

    fun offerNotificationPermission(permissionRequired: Boolean): Boolean {
        if (notificationPermissionOfferedThisSession) return false
        notificationPermissionOfferedThisSession = true
        return permissionRequired && notificationPermissionDenials < 2
    }

    fun recordNotificationPermissionResult(granted: Boolean?) {
        notificationPermissionOfferedThisSession = true
        // A cancelled system dialog is not a denial.
        if (granted == false) {
            notificationPermissionDenials = (notificationPermissionDenials + 1).coerceAtMost(2)
        }
    }

    /** backgroundMusic */
    var isBackgroundMusicMute: Boolean
        get() = sharedPreferences.getBoolean(PREF_IS_BACKGROUND_MUSIC_MUTE, true)
        set(value) = sharedPreferences.edit { it.putBoolean(PREF_IS_BACKGROUND_MUSIC_MUTE, value) }

    fun clearAll() {
        sharedPreferences
            .edit()
            .apply {
                remove(PREF_KEY_ID)
                remove(PREF_USER_TOKEN)
                remove(PREF_REFRESH_TOKEN)
                remove(PREF_PARENT_ID_TOKEN)
                remove(PREF_PARENT_REFRESH_TOKEN)
                remove(PREF_TOKEN_EXPIRE_TIME)
            }
            .apply()
    }

    private fun updateTokenTime() {
        tokenExpireTimeStamp = System.currentTimeMillis() + EXPIRE_TIME_INTERVAL * 1000
    }

    fun isTokenExpired(): Boolean {
        return tokenExpireTimeStamp - EXPIRE_TO_TOLERANCE < System.currentTimeMillis()
    }
}
