package ir.kidzyland.data.preferences

import android.content.SharedPreferences
import androidx.core.content.edit
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.domain.models.environment.EnvironmentType


class EnvironmentPreferences(private val sharedPreferences: SharedPreferences) {

    val defaultEnvironmentType: EnvironmentType =
        if (BuildConfig.DEBUG) {
            EnvironmentType.SANDBOX
        } else {
            EnvironmentType.PRODUCTION
        }

    var currentEnvironmentType: EnvironmentType
        get() = sharedPreferences.getString(
            CURRENT_ENVIRONMENT_TYPE_KEY,
            defaultEnvironmentType.name
        ).let {
            runCatching {
                EnvironmentType.valueOf(
                    it ?: EnvironmentType.SANDBOX.name
                )
            }.getOrDefault(EnvironmentType.SANDBOX)
        }
        set(value) = sharedPreferences.edit {
            putString(CURRENT_ENVIRONMENT_TYPE_KEY, value.name)
        }

    companion object {
        const val CURRENT_ENVIRONMENT_TYPE_KEY = "current_environment_type_key"


    }

}
