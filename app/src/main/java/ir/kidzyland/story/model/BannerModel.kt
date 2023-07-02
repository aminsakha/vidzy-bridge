package ir.kidzyland.story.model


data class BannerModel(
    val id: Int,
    val entityId: Int,
    val bannerType: String?,
    val description: String?,
    val file: String?,
    val fileType: String?,
    val image: String?,
    var link: String?,
    val order: String?,
    val title: String?,
    val productIds: List<Int>?,
    val timelineId: Int?
)
