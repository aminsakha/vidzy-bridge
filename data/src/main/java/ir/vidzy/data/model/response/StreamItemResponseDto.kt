package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class StreamItemResponseDto(
    @SerializedName("m3u8Link")
    val link: String,
    val videoHash: String,
    val advertisement: StreamAdsItemDto?
)