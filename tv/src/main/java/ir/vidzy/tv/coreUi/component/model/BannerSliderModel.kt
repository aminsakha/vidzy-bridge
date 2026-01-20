package ir.vidzy.tv.coreUi.component.model

import ir.vidzy.domain.model.Banner

data class BannerSliderModel(
    val id: Long,
    val image: String?,
    var videoHash: String?
)

fun VideoItemModel.toSliderModel(): BannerSliderModel = BannerSliderModel(
    id = videoId,
    image = image,
    videoHash = videoHash
)

fun Banner.toSliderModel(): BannerSliderModel = BannerSliderModel(
    id = -1,
    image = imageHash,
    videoHash = link
)
