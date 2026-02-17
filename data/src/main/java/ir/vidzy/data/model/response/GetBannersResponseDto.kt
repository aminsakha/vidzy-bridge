package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class GetBannersResponseDto(
    val hasError: Boolean,
    val message: String,
    val count: Int,
    val result: List<BannerItemDto>,
    val singleResult: Any?
)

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
