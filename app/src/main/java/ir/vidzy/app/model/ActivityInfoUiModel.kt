package ir.vidzy.app.model

import ir.vidzy.domain.model.ProductInfo

data class ActivityInfoUiModel(
    var disliked: Boolean,
    val entityId: Long,
    var liked: Boolean,
    var numOfDisLikes: Int,
    var numOfLikes: Int,
    val postId: Long,
) {

    fun like() {
        if (disliked) numOfDisLikes--
        disliked = false
        liked = true
        numOfLikes++
    }

    fun removeLike() {
        liked = false
        numOfLikes--
    }

    fun disLike() {
        if (liked) numOfLikes--
        liked = false
        disliked = true
        numOfDisLikes++
    }

    fun removeDisLike() {
        disliked = false
        numOfDisLikes--

    }
}

internal fun ProductInfo.toPresentation(): ActivityInfoUiModel {
    return ActivityInfoUiModel(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}

internal fun ActivityInfoUiModel.toDomain(): ProductInfo {
    return ProductInfo(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}