package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ProductInfo

data class ActivityInfoDto(
    val disliked: Boolean,
    val entityId: Long,
    val favorite: Boolean,
    val liked: Boolean,
    val numOfComments: Int,
    val numOfDisLikes: Int,
    val numOfFavorites: Int,
    val numOfLikes: Int,
    val numOfSaved: Int,
    val numOfShare: Int,
    val postId: Long,
    val saved: Boolean,
)

internal fun ActivityInfoDto.toDomain(): ProductInfo {
    return ProductInfo(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}
