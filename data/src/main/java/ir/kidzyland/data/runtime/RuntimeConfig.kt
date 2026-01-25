package ir.kidzyland.data.runtime

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import ir.kidzyland.data.preferences.StoryPreferences

object RuntimeConfig {

    private const val PREF_NAME = "parande_runtime_config"
    private const val KEY_ENVIRONMENT = "active_environment"

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var storyPreferences: StoryPreferences
    private lateinit var productionEnvironment: ParandeEnvironment
    private lateinit var sandboxEnvironment: ParandeEnvironment

    private var currentEnvironment: EnvironmentType = EnvironmentType.PRODUCTION

    fun initialize(
        context: Context,
        preferences: StoryPreferences,
        productionEnv: ParandeEnvironment,
        sandboxEnv: ParandeEnvironment,
        defaultEnvironment: EnvironmentType,
    ) {
        storyPreferences = preferences
        productionEnvironment = productionEnv
        sandboxEnvironment = sandboxEnv
        if (!::sharedPreferences.isInitialized) {
            sharedPreferences =
                context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        }

        val storedType = sharedPreferences.getString(KEY_ENVIRONMENT, null)?.let {
            runCatching { EnvironmentType.valueOf(it) }.getOrNull()
        } ?: defaultEnvironment
        setEnvironmentInternal(storedType, persist = false)
    }

    val env: ParandeEnvironment
        get() = if (currentEnvironment == EnvironmentType.PRODUCTION) {
            productionEnvironment
        } else {
            sandboxEnvironment
        }

    val environmentType: EnvironmentType
        get() = currentEnvironment


    fun setEnvironment(type: EnvironmentType) {
        Log.d(
            "DeveloperSettings",
            "setEnvironment type :${type.name}",
        )
        if (currentEnvironment == type) return
        setEnvironmentInternal(type, persist = true)
    }

    private fun setEnvironmentInternal(type: EnvironmentType, persist: Boolean) {
        currentEnvironment = type
        if (persist && ::sharedPreferences.isInitialized) {
            sharedPreferences.edit {
                putString(KEY_ENVIRONMENT, type.name)
            }
        }
    }

    var accessToken: String?
        get() = ensurePreferences().userToken
        set(value) {
            ensurePreferences().userToken = value
        }

    var refreshToken: String?
        get() = ensurePreferences().refreshToken
        set(value) {
            ensurePreferences().refreshToken = value
        }

    private fun ensurePreferences(): StoryPreferences {
        check(::storyPreferences.isInitialized) { "RuntimeConfig is not initialized." }
        return storyPreferences
    }
}

enum class EnvironmentType {
    PRODUCTION,
    SANDBOX
}
