package ir.vidzy.data.model.response

import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.ProductType

data class HomeItemDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val userPostInfo: UserPostInfoDto?,
    val videoHash: String?,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val order: Long,
    val ageRange: Int?,
    val publishYear: Long?,
) : ProductItemDto()

internal fun HomeItemDto.toDomain(): HomeProduct {
    var productType: ProductType = ProductType.Banner
    if (!cmsProductTypeUniqueId.isNullOrBlank()) {
        productType =
            when (cmsProductTypeUniqueId) {
                "serial" -> ProductType.Serial
                "season" -> ProductType.Season
                "episode" -> ProductType.Episode
                else -> ProductType.Film
            }
    }

    return HomeProduct(
        entityId = entityId,
        type = productType,
        name = name,
        description = description,
        thumbnail = imageHash,
        isFaved = userPostInfo?.favorite ?: kotlin.run { false },
        videoHash = videoHash,
        jsonAnimationHash = jsonAnimationHash,
        link = link,
        gifHash = gifHash,
        ageRange = ageRange,
        postId = postId,
        desktopCover = null
    )
}
