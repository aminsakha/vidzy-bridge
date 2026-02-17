package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.StreamAds

data class StreamAdsItemDto(
    @SerializedName("m3u8Link")
    val link: String,
    val videoHash: String,
    @SerializedName("skippable")
    val isSkippable: Boolean,
    @SerializedName("link")
    val actionLink: String?,
    val skipAfterInSeconds: Int,
    val duration: Int,
    val imageHash: String?,
    val name: String?
)

internal fun StreamAdsItemDto.toDomain(): StreamAds {
    return StreamAds(
        videoHash,
        link,
        isSkippable,
        actionLink,
        skipAfterInSeconds,
        duration,
        imageHash,
        name
    )
}
