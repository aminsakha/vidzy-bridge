package ir.vidzy.data.model.response



data class FilmBannerItem(
    val entityId: Long,
    val postId: Long,
    val name: String,
    val imageHash: String,
    val gifHash: String?,
    val jsonAnimationHash: String?,
    val link: String,
    val order: Int
)