package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.Challenge

data class ChallengeDTO(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    val targetProducts: List<TargetProductDTO>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?
)

internal fun ChallengeDTO.toDomain(): Challenge = Challenge(
    entityId = entityId,
    name = name,
    termsAndConditions = termsAndConditions,
    fromDateTime = fromDateTime,
    toDateTime = toDateTime,
    winnersPageUrl = winnersPageUrl,
    backgroundImage = backgroundImage,
    winnersAnnouncementDateTime = winnersAnnouncementDateTime,
    prize = prize,
    targetProducts = targetProducts.map { it.toDomain() },
    expired = expired
)
