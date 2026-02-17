package ir.vidzy.data.preferences

import android.content.SharedPreferences
import androidx.core.content.edit
import ir.vidzy.data.BuildConfig
import ir.vidzy.domain.model.environment.EnvironmentType


class EnvironmentPreferences(private val sharedPreferences: SharedPreferences) {

    val defaultEnvironmentType: EnvironmentType =
        if (BuildConfig.DEBUG) {
            EnvironmentType.SANDBOX
        } else {
            EnvironmentType.PRODUCTION
        }

    var currentEnvironmentType: EnvironmentType?
        get() = sharedPreferences.getString(
            CURRENT_ENVIRONMENT_TYPE_KEY,
            defaultEnvironmentType.name
        )?.let {
            runCatching { EnvironmentType.valueOf(it) }.getOrNull()
        }
        set(value) = sharedPreferences.edit {
            putString(CURRENT_ENVIRONMENT_TYPE_KEY, value?.name)
        }

    companion object {
        const val CURRENT_ENVIRONMENT_TYPE_KEY = "current_environment_type_key"


    }

}
