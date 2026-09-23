package ir.vidzy.tv.common.component.model

import ir.vidzy.domain.model.Banner

data class BannerSliderModel(
    val id: Long,
    val image: String?,
    var videoHash: String?,
    val bannerLink: String?,
)

fun VideoItemModel.toSliderModel(): BannerSliderModel =
    BannerSliderModel(
        id = videoId,
        image = desktopCover,
        videoHash = videoHash,
        bannerLink = bannerLink
    )

fun Banner.toSliderModel(): BannerSliderModel =
    BannerSliderModel(
        id = -1,
        image = desktopCover,
        videoHash = gifHash ?: jsonAnimationHash,
        bannerLink = link,
    )
