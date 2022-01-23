package ir.kidzyland.data.preferences

import android.content.SharedPreferences
import android.text.TextUtils
import javax.inject.Inject

class StoryPreferences @Inject constructor(private val sharedPreferences: SharedPreferences) {

    companion object {
        private const val PREF_KEY_ID = "Pref_key_id"
        private const val PREF_USER_TOKEN = "Pref_user_token"
        private const val PREF_REFRESH_TOKEN = "Pref_refresh_token"


        //check for update
        private const val PREF_CHECKED_UPDATE_ONCE = "Pref_check_update_once"

        //onboarding
        private const val PREF_SHOW_ONBOARDING = "Pref_show_onboarding"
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
        set(value) = sharedPreferences.edit {
            it.putString(PREF_USER_TOKEN, value)
        }

    var refreshToken: String?
        get() = sharedPreferences.getString(PREF_REFRESH_TOKEN, null)
        set(value) = sharedPreferences.edit {
            it.putString(PREF_REFRESH_TOKEN, value)
        }


    fun isUserLoggedIn(): Boolean {
        return !TextUtils.isEmpty(userToken)
    }

    /**
     * Update
     */
    var updateCheckedOnce: Boolean
        get() = sharedPreferences.getBoolean(PREF_CHECKED_UPDATE_ONCE, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_CHECKED_UPDATE_ONCE, value)
        }

    /**
     * Onboarding
     */
    var onboardingViewed: Boolean
        get() = sharedPreferences.getBoolean(PREF_SHOW_ONBOARDING, false)
        set(value) = sharedPreferences.edit {
            it.putBoolean(PREF_SHOW_ONBOARDING, value)
        }


    fun clearAll() {
        sharedPreferences.edit().apply {
            remove(PREF_KEY_ID)
            remove(PREF_USER_TOKEN)
            remove(PREF_REFRESH_TOKEN)
        }.apply()
    }

}