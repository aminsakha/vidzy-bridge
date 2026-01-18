package ir.vidzy.data.model.response

data class ChallengeResponseDto(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    val targetProducts: List<TargetProductDto>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?,
    val displayType: String
)

data class TargetProductDto(
    val entityId: String,
    val name: String?,
    val imageHash: String?
)
