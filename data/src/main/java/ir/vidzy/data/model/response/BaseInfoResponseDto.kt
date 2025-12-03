package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class AboutUsResponseDto(
    @SerializedName("persianTitle") val title: String,
    val description: String?
)

data class PrivacyResponseDto(
    @SerializedName("persianTitle") val title: String,
    val description: String?
)