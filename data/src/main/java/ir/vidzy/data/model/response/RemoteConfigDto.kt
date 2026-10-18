package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.RemoteConfigInfo

data class RemoteConfigDto(
    @SerializedName("singleResult") private val singleResult: RemoteConfigSingleResultDto?,
    @SerializedName("app-settings") private val rootAppSettings: AppSettingsDto?,
    @SerializedName("shared-setting") private val rootSharedSetting: SharedSettingDto?,
    @SerializedName("premium-policy-settings")
    private val rootPremiumPolicySettings: PremiumPolicySettingsDto?,
    @SerializedName("features-flag") private val rootFeaturesFlag: FeaturesFlagDto?,
) {
    val appSettings: AppSettingsDto?
        get() = singleResult?.appSettings ?: rootAppSettings

    val sharedSetting: SharedSettingDto?
        get() = singleResult?.sharedSetting ?: rootSharedSetting

    val premiumPolicySettings: PremiumPolicySettingsDto?
        get() = singleResult?.premiumPolicySettings ?: rootPremiumPolicySettings

    val featuresFlag: FeaturesFlagDto?
        get() = singleResult?.featuresFlag ?: rootFeaturesFlag
}

internal fun RemoteConfigDto.toDomain(
    currentVersionCode: Int,
    isForceUpdate: Boolean,
    needForceLogout: Boolean,
): RemoteConfigInfo {
    val isUpdateReady = (appSettings?.lastVersion?.toIntOrNull() ?: 0) > currentVersionCode
    val isForce =
        (appSettings?.leastVersion?.toIntOrNull() ?: 0) > currentVersionCode || isForceUpdate

    val features = appSettings?.newFeatures ?: sharedSetting?.newFeatures ?: mutableListOf()

    return RemoteConfigInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title = (appSettings?.title ?: sharedSetting?.title).orEmpty(),
        description =
            (appSettings?.generalDescription ?: sharedSetting?.generalDescription).orEmpty(),
        link = sharedSetting?.link.orEmpty(),
        newFeatures = features,
        podBoxLink = sharedSetting?.podBoxLink.orEmpty(),
        needForceLogout = needForceLogout,
        appAccessEnabled = featuresFlag?.appAccessEnable ?: true,
        loginEnabled = featuresFlag?.loginEnable ?: true,
        challengeEnabled = featuresFlag?.challengeEnable ?: true,
        subscriptionEnabled = featuresFlag?.subscriptionEnable ?: true,
    )
}

data class RemoteConfigSingleResultDto(
    @SerializedName("app-settings") val appSettings: AppSettingsDto?,
    @SerializedName("shared-setting") val sharedSetting: SharedSettingDto?,
    @SerializedName("premium-policy-settings") val premiumPolicySettings: PremiumPolicySettingsDto?,
    @SerializedName("features-flag") val featuresFlag: FeaturesFlagDto?,
)

data class AppSettingsDto(
    @SerializedName("clear-data-on-update") val clearDataOnUpdate: String?,
    @SerializedName("logout-flag") val forceLogoutFlag: Boolean?,
    @SerializedName("force-logout-id") val forceLogoutId: Long?,
    @SerializedName("last-version") val lastVersion: String?,
    @SerializedName("least-version") val leastVersion: String?,
    @SerializedName("new-features") val newFeatures: MutableList<String>?,
    val title: String?,
    @SerializedName("general-description") val generalDescription: String?,
)

data class PremiumPolicySettingsDto(
    @SerializedName("allowed-watch-time-film") val allowedWatchTimeFilm: Int?
)

data class SharedSettingDto(
    @SerializedName("new-features") val newFeatures: MutableList<String>?,
    val title: String?,
    @SerializedName("general-description") val generalDescription: String?,
    @SerializedName("watch-time-report-interval-minutes") val watchTimeReportIntervalMinutes: Int?,
    @SerializedName("podbox-link") val podBoxLink: String?,
    @SerializedName("default-quality") val defaultQuality: String?,
    @SerializedName("support-number") val supportNumber: String?,
    val link: String?,
)

data class FeaturesFlagDto(
    @SerializedName("app-access-enable") val appAccessEnable: Boolean?,
    @SerializedName("challenge-enable") val challengeEnable: Boolean?,
    @SerializedName("subscription-enable") val subscriptionEnable: Boolean?,
    @SerializedName("login-enable") val loginEnable: Boolean?,
)
