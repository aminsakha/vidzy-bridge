package ir.vidzy.domain.model

data class Banner(
    val id: String,
    val imageHash: String, // hash
    val gifHash: String?,
    val jsonAnimationHash: String?,
    val link: String?,
    val type: BannerType,
    val desktopCover: String?
)
