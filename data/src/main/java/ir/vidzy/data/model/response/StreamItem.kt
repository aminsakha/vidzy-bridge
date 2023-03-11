package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class StreamItem(
    val consumLink: String,
    val produceLink: String,
    val manifest: String,
    @SerializedName("m3u8Link")
    val link: String,
    val videoHash: String,
    val advertisement: StreamItem?
)