package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class AboutUsResponse(
    @SerializedName("persianTitle") val title: String,
    val description: String?
)

data class PrivacyResponse(
    @SerializedName("persianTitle") val title: String,
    val description: String?
)

data class MainPageListResponse(
    @SerializedName("englishTitle") val queryName: String,
    @SerializedName("persianTitle") val title: String
)