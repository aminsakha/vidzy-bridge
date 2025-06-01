package ir.kidzyland.domain.models

data class Banner(
    val postId: Int,
    val entityId: Int,
    val bannerType: BannerType,
    val description: String?,
    val file: String?,
    val fileType: String?,
    val image: String?,
    val link: String?,
    val order: String?,
    val title: String?,
)

enum class BannerType {
    NEWS,
    SLIDER,
}
