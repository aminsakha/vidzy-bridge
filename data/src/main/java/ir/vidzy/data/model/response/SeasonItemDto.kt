package ir.vidzy.data.model.response

import ir.vidzy.domain.model.Season

data class SeasonItemDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    var episodes: List<VideoItemDto>?,
    val desktopCoverHash: String?
) : ProductItemDto()

internal fun SeasonItemDto.toDomain(): Season {
    return Season(
        postId = postId,
        entityId = entityId,
        name = name,
        description = description,
        price = price,
        thumbnail = imageHash,
        episodes = episodes?.map { it.toDomain() },
        desktopCover = desktopCoverHash
    )
}
