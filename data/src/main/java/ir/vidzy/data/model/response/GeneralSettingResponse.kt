package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class GeneralSettingResponse(
    @SerializedName("appSettings")
    val appSettings: AppSettingsResponse,
    val campaign: Boolean,
    val defaultQuality: String?,
    val description: String,
    val howMuchMinutesShouldFilmWatchTimeToBeSentToBackend: Int,
    val link: String,
    val market: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String,
    @SerializedName("premiumPolicySettings")
    val premiumPolicySettings: PremiumPolicySettingsResponse,
    @SerializedName("rateSettings")
    val rateSettings: RateSettingsResponse,
    val supportNumber: String,
    val title: String
)