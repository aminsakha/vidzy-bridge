package ir.kidzyland.data.models.response

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.RemoteConfig

data class RemoteConfigDTO(
    @SerializedName("app-setting") val appSetting: AppConfigDTO? = null,
    @SerializedName("challenge-setting") val challengeSetting: ChallengeConfigDTO? = null,
    @SerializedName("shared-setting") val sharedSetting: SharedConfigDTO? = null,
    @SerializedName("features-flag") val featuresFlag: FeaturesFlagDTO? = null,
)

data class AppConfigDTO(
    @SerializedName("last-version") val lastVersion: String? = null,
    @SerializedName("least-version") val leastVersion: String? = null,
    val title: String? = null,
    @SerializedName("general-description") val generalDescription: String? = null,
    @SerializedName("new-features") val newFeatures: List<String>? = null,
)

data class SharedConfigDTO(
    val link: String? = null,
    @SerializedName("podbox-link") val podBoxLink: String? = null,
    val environment: String? = null,
    @SerializedName("listen-time-report-interval-minutes")
    val listenTimeReportIntervalMinutes: Int? = null,
    @SerializedName("enable-send-sms") val enableSendSms: Boolean? = null,
    @SerializedName("user-changed-slider-timer-count") val userChangedSliderTimerCount: Int? = null,
    @SerializedName("tiny-link") val tinyLink: Boolean? = null,
)

data class ChallengeConfigDTO(
    @SerializedName("challenges-user-group-hash") val challengesUserGroupHash: String? = null
)

data class FeaturesFlagDTO(
    @SerializedName("challenge-enable") val challengeEnable: Boolean? = null,
    @SerializedName("subscription-enable") val subscriptionEnable: Boolean? = null,
    @SerializedName("login-enable") val loginEnable: Boolean? = null,
    @SerializedName("app-access-enable") val appAccessEnable: Boolean? = null,
    @SerializedName("interactive-stories-enable") val interactiveStoriesEnable: Boolean? = null,
)

internal fun RemoteConfigDTO.toDomain(currentVersionCode: Int?): RemoteConfig {
    val appSetting = appSetting
    val sharedSetting = sharedSetting

    val lastVersion = appSetting?.lastVersion?.toIntOrNull()
    val leastVersion = appSetting?.leastVersion?.toIntOrNull()
    val isUpdateReady = currentVersionCode != null && lastVersion != null && lastVersion > currentVersionCode
    val isForce = currentVersionCode != null && leastVersion != null && leastVersion > currentVersionCode

    val newFeatures = appSetting?.newFeatures ?: emptyList()

    return RemoteConfig(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title = appSetting?.title ?: "",
        description = appSetting?.generalDescription ?: "",
        link = sharedSetting?.link ?: "",
        newFeatures = newFeatures.toMutableList(),
        podBoxLink = sharedSetting?.podBoxLink ?: "",
        userChangedSliderTimerCount = sharedSetting?.userChangedSliderTimerCount,
        challengeEnable = featuresFlag?.challengeEnable ?: true,
        loginEnable = featuresFlag?.loginEnable ?: true,
        appAccessEnable = featuresFlag?.appAccessEnable ?: true,
        interactiveStoriesEnable = featuresFlag?.interactiveStoriesEnable ?: true,
    )
}
