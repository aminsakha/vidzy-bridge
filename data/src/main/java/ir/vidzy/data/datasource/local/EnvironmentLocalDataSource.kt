package ir.vidzy.data.datasource.local


import ir.vidzy.data.environment.ProductionEnvironmentConfig
import ir.vidzy.data.environment.SandboxEnvironmentConfig
import ir.vidzy.data.preferences.EnvironmentPreferences
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.model.environment.EnvironmentConfig
import ir.vidzy.domain.model.environment.EnvironmentType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnvironmentLocalDataSource @Inject constructor(
    private val storyPreferences: VidzyPreferences,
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

    var currentEnvironmentType: EnvironmentType?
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

    fun getImageBaseUrl(): String {
        return getEnvironmentConfig().imageBaseUrl
    }

    fun getVideoBaseUrl(): String {
        return getEnvironmentConfig().videoBaseUrl
    }

}
