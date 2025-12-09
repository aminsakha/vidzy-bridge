package ir.kidzyland.story.model


data class BannerModel(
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
