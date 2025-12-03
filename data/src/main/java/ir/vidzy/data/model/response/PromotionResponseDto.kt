package ir.vidzy.data.model.response

data class PromotionResponseDto(
    val entityId: String,
    val name: String?,
    val description: String?,
    val link: String?,
    val imageHash: String?,
    val gifHash: String?,
    val videoHash: String?,
    val jsonAnimationHash: String?,
)