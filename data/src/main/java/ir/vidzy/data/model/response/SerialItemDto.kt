package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video

data class SerialItemDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val ageRange: Int,
    val desktopCoverHash: String?
) : ProductItemDto()

internal fun SerialItemDto.toDomain(): Video {
    return Video(
        postId = postId,
        entityId = entityId,
        name = name,
        description = description,
        thumbnail = imageHash,
        ageRange = ageRange,
        type = ProductType.Serial,
        isFaved = false,
        videoHash = null,
        duration = null,
        desktopCover = desktopCoverHash
    )
}
