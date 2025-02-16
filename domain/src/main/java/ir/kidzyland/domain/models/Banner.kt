package ir.kidzyland.domain.models

data class Banner(
    val id: Int,
    val entityId: Int,
    val bannerType: BannerType,
    val description: String?,
    val file: String?,
    val fileType: String?,
    val image: String?,
    val link: String?,
    val order: String?,
    val title: String?,
    val productIds: List<Int>?,
    val timelineId: Int?
)

enum class BannerType(val value: String) {
    NEWS("news"),
    SLIDER("slider"),
    NONE("none")
}