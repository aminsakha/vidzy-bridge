package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class StreamItem(
    @SerializedName("m3u8Link")
    val link: String,
    val videoHash: String,
    val advertisement: StreamAdsItem?
)