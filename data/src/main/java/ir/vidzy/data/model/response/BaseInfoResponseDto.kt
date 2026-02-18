package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class AboutUsDto(
    @SerializedName("persianTitle") val title: String,
    val description: String?
)
