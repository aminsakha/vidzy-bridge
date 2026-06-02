package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.Stream

data class StreamItemResponseDto(
    @SerializedName("m3u8Link") val link: String,
    val videoHash: String,
    val advertisement: StreamAdsItemDto?,
)

internal fun StreamItemResponseDto.toDomain(userToken: String): Stream =
    Stream(userToken, videoHash, link, advertisement?.toDomain())
