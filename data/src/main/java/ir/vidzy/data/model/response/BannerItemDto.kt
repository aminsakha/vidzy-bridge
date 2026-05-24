package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.data.model.entity.BannerEntity

data class BannerItemDto(
    val entityId: Long,
    val postId: Long,
    val name: String,
    val image: String,
    val description: String?,
    val targetProducts: List<Any>,
    val order: String,
    @SerializedName("banner-type")
    val bannerType: String,
    @SerializedName("desktop-image")
    val desktopImage: String,
    @SerializedName("mobile-image")
    val mobileImage: String,
    val link: String,
    @SerializedName("json-animation")
    val jsonAnimation: String,
    @SerializedName("video-hash")
    val videoHash: String
)

internal fun BannerItemDto.toEntity(): BannerEntity {
    val dtoBannerType = bannerType as String?
    val dtoEntityId = entityId as Long?
    val dtoPostId = postId as Long?
    val idType = dtoBannerType ?: "unknown"

    return BannerEntity(
        id = "${idType}_${dtoEntityId ?: 0L}_${dtoPostId ?: 0L}",
        entityId = dtoEntityId,
        postId = dtoPostId,
        name = name as String?,
        description = description,
        orderValue = order as String?,
        bannerType = dtoBannerType,
        desktopImage = image as String?,
        mobileImage = mobileImage as String?,
        link = link as String?,
        jsonAnimation = jsonAnimation as String?,
        videoHash = videoHash as String?
    )
}
