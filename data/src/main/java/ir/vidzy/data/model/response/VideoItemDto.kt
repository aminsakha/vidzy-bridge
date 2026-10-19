package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video

data class VideoItemDto(
    override val postId: Long,
    override val entityId: Long,
    val numOfLikes: Int,
    val numOfDisLikes: Int,
    val numOfShare: Int?,
    val numOfFavorites: Int,
    val numOfComments: Int,
    val homatTemplateCode: String,
    override val cmsProductTypeUniqueId: String,
    val cmsProductTypeName: String,
    override val name: String,
    override val description: String?,
    override val imageHash: String?,
    val videoHash: String?,
    override val price: Int,
    val tags: List<String>,
    val ageRange: Int,
    val order: Long?,
    val publishYear: Long?,
    val duration: Int?,
    val enablingAds: Boolean?,
    val teaserVideoHash: String,
    val englishTitle: String,
    val desktopCoverHash: String
) : ProductItemDto()

internal fun VideoItemDto.toDomain(): Video {
    val productType =
        when (cmsProductTypeUniqueId) {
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
        isFaved = false,
        videoHash = videoHash,
        ageRange = ageRange,
        duration = duration,
        desktopCover = desktopCoverHash,
        productTypeName = cmsProductTypeName,
    )
}
