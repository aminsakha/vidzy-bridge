package ir.vidzy.app.model

import ir.vidzy.domain.model.ProductInfo

data class ActivityInfoUiModel(
    val disliked: Boolean,
    val entityId: Long,
    val liked: Boolean,
    val numOfDisLikes: Int,
    val numOfLikes: Int,
    val postId: Long,
) {

    fun like(): ActivityInfoUiModel =
        copy(
            liked = true,
            disliked = false,
            numOfLikes = numOfLikes + 1,
            numOfDisLikes = if (disliked) numOfDisLikes - 1 else numOfDisLikes,
        )

    fun removeLike(): ActivityInfoUiModel =
        copy(
            liked = false,
            numOfLikes = numOfLikes - 1,
        )

    fun disLike(): ActivityInfoUiModel =
        copy(
            disliked = true,
            liked = false,
            numOfDisLikes = numOfDisLikes + 1,
            numOfLikes = if (liked) numOfLikes - 1 else numOfLikes,
        )

    fun removeDisLike(): ActivityInfoUiModel =
        copy(
            disliked = false,
            numOfDisLikes = numOfDisLikes - 1,
        )
}

internal fun ProductInfo.toPresentation(): ActivityInfoUiModel {
    return ActivityInfoUiModel(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}

internal fun ActivityInfoUiModel.toDomain(): ProductInfo {
    return ProductInfo(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}
