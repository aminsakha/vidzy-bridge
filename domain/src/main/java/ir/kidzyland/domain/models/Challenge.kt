package ir.kidzyland.domain.models

data class Challenge(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    val targetProducts: List<TargetProduct>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?
)

data class TargetProduct(
    val entityId: String,
    val name: String?,
    val imageHash: String?
)