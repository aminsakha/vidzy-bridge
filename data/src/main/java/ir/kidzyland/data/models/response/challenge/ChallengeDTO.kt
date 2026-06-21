package ir.kidzyland.data.models.response.challenge

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.challenge.Challenge

data class ChallengeDTO(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    @SerializedName("targetProducts") val storyDetails: List<ChallengeStoryDetailsDTO>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?,
)

internal fun ChallengeDTO.toDomain(): Challenge =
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
        challengeStoryDetails = storyDetails.map { it.toDomain() },
        expired = expired,
    )
