package ir.kidzyland.domain.models

data class Banner(
    val entityId: Long,
    val name: String,
    val type: BannerType,
    val imageUrl: String,
    val link: String?,
)

enum class BannerType {
    HomePage,
    InteractiveStory,
    Challenge,
}
