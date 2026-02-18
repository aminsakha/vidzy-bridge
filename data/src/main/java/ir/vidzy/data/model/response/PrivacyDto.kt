package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class PrivacyDto(
    @SerializedName("persianTitle") val title: String,
    val description: String?
)
