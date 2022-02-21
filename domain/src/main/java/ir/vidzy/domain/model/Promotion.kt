package ir.vidzy.domain.model

data class Promotion(
    val id: String,
    val title: String?,
    val description: String?,
    val link: String?,
    val hash: String,
    val type: PromotionType
)

enum class PromotionType { IMAGE, GIF, VIDEO, LOTTIE }