package ir.kidzyland.story.model

import ir.kidzyland.domain.models.Banner


data class BannerUiModel(
    val postId: Int,
    val entityId: Int,
    val description: String?,
    val file: String?,
    val fileType: String?,
    val image: String?,
    val link: String?,
    val order: String?,
    val title: String?,
    val openWithWebView: Boolean,
)

internal fun Banner.toPresentation(): BannerUiModel {
    return BannerUiModel(
        postId,
        entityId,
        description,
        file,
        fileType,
        image,
        link,
        order,
        title,
        openWithWebView
    )
}
