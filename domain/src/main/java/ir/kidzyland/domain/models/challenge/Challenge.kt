package ir.kidzyland.domain.models.challenge

data class Challenge(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    val challengeStoryDetails: List<ChallengeStoryDetails>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?,
    val backgroundImageRectangular: String? = null,
    val showWinners: Boolean = false,
    val started: Boolean = false,
)
