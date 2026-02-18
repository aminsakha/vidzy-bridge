package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.UpdateInfo

data class GeneralSettingDto(
    @SerializedName("appSettings")
    val appSettings: AppSettingsDto,
    val campaign: Boolean,
    val defaultQuality: String?,
    val description: String,
    val howMuchMinutesShouldFilmWatchTimeToBeSentToBackend: Int,
    val link: String,
    val market: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String,
    @SerializedName("premiumPolicySettings")
    val premiumPolicySettings: PremiumPolicySettingsDto,
    @SerializedName("rateSettings")
    val rateSettings: RateSettingsDto,
    val supportNumber: String?,
    val title: String
)

internal fun GeneralSettingDto.toDomain(
    currentVersionCode: Int,
    isForceUpdate: Boolean,
    needForceLogout: Boolean
): UpdateInfo {
    val isUpdateReady = try {
        appSettings.lastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        appSettings.leastVersion.toInt() > currentVersionCode || isForceUpdate
    } catch (e: Exception) {
        false
    }

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title, description, link, newFeatures, podBoxLink, needForceLogout = needForceLogout
    )
}
