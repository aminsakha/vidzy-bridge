package ir.vidzy.domain.model

data class Season(
    val postId: Long,
    val entityId: Long,
    val type: ProductType = ProductType.Season,
    val name: String,
    val description: String?,
    val price: Int,
    val thumbnail: String?,
    var episodes: List<Video>?,
    val desktopCover: String?
)
