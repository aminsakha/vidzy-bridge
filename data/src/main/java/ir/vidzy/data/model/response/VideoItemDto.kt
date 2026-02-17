package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video

data class VideoItemDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val userPostInfo: UserPostInfoDto?,
    val videoHash: String?,
    val ageRange: Int,
    val publishYear: Long,
    val order: Long,
    val duration: Int?
) : ProductItemDto()

internal fun VideoItemDto.toDomain(): Video {
    val productType = when (cmsProductTypeUniqueId) {
        "serial" -> ProductType.Serial
        "season" -> ProductType.Season
        "episode" -> ProductType.Episode
        else -> ProductType.Film
    }
    return Video(
        postId = postId,
        entityId = entityId,
        type = productType,
        name = name,
        description = description,
        thumbnail = imageHash,
        isFaved = userPostInfo?.favorite ?: kotlin.run { false },
        videoHash = videoHash,
        ageRange = ageRange,
        duration = duration
    )
}
