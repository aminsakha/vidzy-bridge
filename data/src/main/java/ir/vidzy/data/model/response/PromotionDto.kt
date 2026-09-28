package ir.vidzy.data.model.response

import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.BannerType

data class PromotionDto(
    val entityId: String,
    val name: String?,
    val description: String?,
    val link: String?,
    val imageHash: String?,
    val gifHash: String?,
    val videoHash: String?,
    val jsonAnimationHash: String?,
)

internal fun PromotionDto.toDomain(): Banner? {
    var promotionType = BannerType.IMAGE
    var hash: String? = null

    if (!imageHash.isNullOrBlank()) {
        promotionType = BannerType.IMAGE
        hash = imageHash
    }

    if (!gifHash.isNullOrBlank()) {
        promotionType = BannerType.GIF
        hash = gifHash
    }

    if (!videoHash.isNullOrBlank()) {
        promotionType = BannerType.VIDEO
        hash = videoHash
    }

    if (!jsonAnimationHash.isNullOrBlank()) {
        promotionType = BannerType.LOTTIE
        hash = jsonAnimationHash
    }

    if (hash.isNullOrBlank()) return null

    return Banner(
        id = entityId,
        imageHash = hash,
        gifHash = gifHash,
        link = link,
        jsonAnimationHash = jsonAnimationHash,
        type = promotionType,
        desktopCover = null
    )
}
