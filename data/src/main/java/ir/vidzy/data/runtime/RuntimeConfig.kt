package ir.vidzy.data.runtime

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import ir.vidzy.data.BuildConfig
import ir.vidzy.data.preferences.VidzyPreferences

object RuntimeConfig {

    private const val PREF_NAME = "vidzy_runtime_config"
    private const val KEY_ENVIRONMENT = "active_environment"

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var vidzyPreferences: VidzyPreferences
    private lateinit var productionEnvironment: VidzyEnvironment
    private lateinit var sandboxEnvironment: VidzyEnvironment

    private var currentEnvironment: EnvironmentType = EnvironmentType.PRODUCTION

    fun initialize(
        context: Context,
        preferences: VidzyPreferences,
        productionEnv: VidzyEnvironment,
        sandboxEnv: VidzyEnvironment,
        defaultEnvironment: EnvironmentType,
    ) {
        vidzyPreferences = preferences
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

    val env: VidzyEnvironment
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

    private fun ensurePreferences(): VidzyPreferences {
        check(::vidzyPreferences.isInitialized) { "RuntimeConfig is not initialized." }
        return vidzyPreferences
    }

    val testerMobileNumber: String
        get() = BuildConfig.TESTER_MOBILE_NUMBER

    val testerRefreshToken: String
        get() = BuildConfig.TESTER_REFRESH_TOKEN

    val testerUserId: String
        get() = BuildConfig.TESTER_USER_ID

    val testerUsername: String
        get() = BuildConfig.TESTER_USERNAME

    val defaultVideoQuality: String
        get() = BuildConfig.DEFAULT_QUALITY
}

enum class EnvironmentType {
    PRODUCTION,
    SANDBOX
}
