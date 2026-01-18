package ir.vidzy.domain.model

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
    val prize: String?,
    val displayType: DisplayType
)

data class TargetProduct(
    val entityId: String,
    val name: String?,
    val imageHash: String?
)


enum class DisplayType {
    CLASSIC, CARD
}