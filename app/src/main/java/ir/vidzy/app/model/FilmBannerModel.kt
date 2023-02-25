package ir.vidzy.app.model

data class FilmBannerModel(
    val entityId: Long,
    val postId: Long,
    val imageHash: String,
    val gifHash: String,
    val jsonAnimationHash: String,
    val link: String,
    val order: Int
)