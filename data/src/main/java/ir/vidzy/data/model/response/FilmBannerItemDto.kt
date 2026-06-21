package ir.vidzy.data.model.response

import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.BannerType

data class FilmBannerItemDto(
    val entityId: Long,
    val postId: Long,
    val name: String,
    val imageHash: String,
    val gifHash: String?,
    val jsonAnimationHash: String?,
    val link: String,
    val order: Int,
)

internal fun FilmBannerItemDto.toDomain(): Banner {
    return Banner(
        id = entityId.toString(),
        imageHash = imageHash,
        gifHash = gifHash,
        link = link,
        jsonAnimationHash = jsonAnimationHash,
        type = BannerType.IMAGE,
    )
}
