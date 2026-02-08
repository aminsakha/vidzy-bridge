package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class GeneralSettingResponseDto(
    @SerializedName("appSettings")
    val appSettings: AppSettingsResponseDto,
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