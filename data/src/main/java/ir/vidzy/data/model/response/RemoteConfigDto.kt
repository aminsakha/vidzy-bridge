package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.RemoteConfigInfo

data class RemoteConfigDto(
    @SerializedName("app-settings")
    val appSettings: AppSettingsDto?,
    @SerializedName("shared-setting")
    val sharedSetting: SharedSettingDto?,
    @SerializedName("premium-policy-settings")
    val premiumPolicySettings: PremiumPolicySettingsDto?
)

internal fun RemoteConfigDto.toDomain(
    currentVersionCode: Int,
    isForceUpdate: Boolean,
    needForceLogout: Boolean
): RemoteConfigInfo {
    val isUpdateReady = try {
        (appSettings?.lastVersion?.toInt() ?: 0) > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        (appSettings?.leastVersion?.toInt() ?: 0) > currentVersionCode || isForceUpdate
    } catch (_: Exception) {
        false
    }

    val features = sharedSetting?.newFeatures ?: mutableListOf()

    return RemoteConfigInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title = sharedSetting?.title.orEmpty(),
        description = sharedSetting?.generalDescription.orEmpty(),
        link = sharedSetting?.link.orEmpty(),
        newFeatures = features,
        podBoxLink = sharedSetting?.podBoxLink.orEmpty(),
        needForceLogout = needForceLogout
    )
}

data class AppSettingsDto(
    @SerializedName("clear-data-on-update")
    val clearDataOnUpdate: String?,
    @SerializedName("logout-flag")
    val forceLogoutFlag: Boolean?,
    @SerializedName("force-logout-Id")
    val forceLogoutId: Long?,
    @SerializedName("last-version")
    val lastVersion: String?,
    @SerializedName("least-version")
    val leastVersion: String?
)

data class PremiumPolicySettingsDto(
    @SerializedName("allowed-watch-time-film")
    val allowedWatchTimeFilm: Int?
)

data class SharedSettingDto(
    @SerializedName("new-featurs")
    val newFeatures: MutableList<String>?,
    val title: String?,
    @SerializedName("general-description")
    val generalDescription: String?,
    @SerializedName("how-much-minutes-should-film-watch-time-to-se-sent-to-backend")
    val howMuchMinutesShouldFilmWatchTimeToBeSentToBackend: Int?,
    @SerializedName("podbox-link")
    val podBoxLink: String?,
    @SerializedName("default-quality")
    val defaultQuality: String?,
    @SerializedName("support-number")
    val supportNumber: String?,
    val link: String?
)
