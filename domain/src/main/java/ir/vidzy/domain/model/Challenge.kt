package ir.vidzy.domain.model

data class Challenge(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    val challengeVideos: List<ChallengeVideo>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?,
    val displayType: ChallengeDisplayType,
)
