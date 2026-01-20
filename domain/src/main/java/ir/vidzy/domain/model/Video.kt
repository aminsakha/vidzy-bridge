package ir.vidzy.domain.model


data class Video(
    val postId: Long,
    val entityId: Long,
    val type: ProductType,
    val name: String,
    val description: String?,
    val thumbnail: String?,
    val isFaved: Boolean,
    val videoHash: String?,
    val ageRange: Int?,
    val duration: Int?,
)


data class VideoGroup(val title: String, val items: List<Video>)