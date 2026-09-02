package ir.vidzy.data.model.response

import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeDisplayType

data class ChallengeDto(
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
    val displayType: String,
)

internal fun ChallengeDto.toDomain(): Challenge =
    Challenge(
        entityId = entityId,
        name = name,
        termsAndConditions = termsAndConditions,
        fromDateTime = fromDateTime,
        toDateTime = toDateTime,
        winnersPageUrl = winnersPageUrl,
        backgroundImage = backgroundImage,
        winnersAnnouncementDateTime = winnersAnnouncementDateTime,
        prize = prize,
        challengeVideos = targetProducts.map { it.toDomain() },
        expired = expired,
        displayType =
            when (displayType) {
                "CLASSIC" -> ChallengeDisplayType.CLASSIC
                "CARD" -> ChallengeDisplayType.CARD
                else -> ChallengeDisplayType.CARD
            },
    )
