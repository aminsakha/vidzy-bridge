package ir.kidzyland.data.source.local

import ir.kidzyland.data.environment.ProductionEnvironmentConfig
import ir.kidzyland.data.environment.SandboxEnvironmentConfig
import ir.kidzyland.data.preferences.EnvironmentPreferences
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.models.environment.EnvironmentConfig
import ir.kidzyland.domain.models.environment.EnvironmentType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnvironmentLocalDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val environmentPreferences: EnvironmentPreferences
) {

    var accessToken: String?
        get() = storyPreferences.userToken
        set(value) {
            storyPreferences.userToken = value
        }

    var refreshToken: String?
        get() = storyPreferences.refreshToken
        set(value) {
            storyPreferences.refreshToken = value
        }

    var currentEnvironmentType: EnvironmentType
        get() = environmentPreferences.currentEnvironmentType
        set(value) {
            environmentPreferences.currentEnvironmentType = value
        }

    fun getEnvironmentConfig(): EnvironmentConfig {
        return when (currentEnvironmentType) {
            EnvironmentType.PRODUCTION -> ProductionEnvironmentConfig
            EnvironmentType.SANDBOX -> SandboxEnvironmentConfig
            null -> SandboxEnvironmentConfig
        }
    }

    fun getApiBaseUrl(): String {
        return getEnvironmentConfig().apiBaseUrl
    }

}
