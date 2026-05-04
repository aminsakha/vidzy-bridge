package ir.kidzyland.data.models.response

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.RemoteConfig


data class RemoteConfigDTO(
    @SerializedName("app-setting")
    val appSetting: AppConfigDTO? = null,
    @SerializedName("common-setting")
    val commonSetting: CommonConfigDTO? = null,
    val description: String? = null,
)

data class AppConfigDTO(
    @SerializedName("last-version")
    val lastVersion: String? = null,
    @SerializedName("least-version")
    val leastVersion: String? = null,
    val title: String? = null,
    @SerializedName("newFeatures")
    val newFeatures: String? = null,
)

data class CommonConfigDTO(
    val link: String? = null,
    val podBoxLink: String? = null,
    val userChangedSliderTimerCount: Int? = null,
)

internal fun RemoteConfigDTO.toDomain(currentVersionCode: Int): RemoteConfig {
    val appSetting = appSetting
    val commonSetting = commonSetting

    val isUpdateReady = try {
        (appSetting?.lastVersion ?: "").toInt() > currentVersionCode
    } catch (_: Exception) {
        false
    }
    val isForce = try {
        (appSetting?.leastVersion ?: "").toInt() > currentVersionCode
    } catch (_: Exception) {
        false
    }

    val newFeature = appSetting?.newFeatures?.split(",") ?: run {
        arrayListOf()
    }

    return RemoteConfig(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title = appSetting?.title ?: "",
        description = description ?: "",
        link = commonSetting?.link ?: "",
        newFeatures = newFeature.toMutableList(),
        podBoxLink = commonSetting?.podBoxLink ?: "",
        userChangedSliderTimerCount = commonSetting?.userChangedSliderTimerCount
    )
}
