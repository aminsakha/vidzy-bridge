package ir.kidzyland.data.models.response.challenge

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.challenge.Challenge

data class ChallengeDTO(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    @SerializedName("targetProducts") val storyItems: List<ChallengeStoryDetailsDTO>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?,
)

internal fun ChallengeDTO.toDomain(imageBaseUrl: String): Challenge =
    Challenge(
        entityId = entityId,
        name = name,
        termsAndConditions = termsAndConditions,
        fromDateTime = fromDateTime,
        toDateTime = toDateTime,
        winnersPageUrl = winnersPageUrl,
        backgroundImage = backgroundImage?.takeIf(String::isNotBlank)?.let { path ->
            if (path.startsWith("https://") || path.startsWith("http://")) path else imageBaseUrl + path
        },
        winnersAnnouncementDateTime = winnersAnnouncementDateTime,
        prize = prize,
        challengeStoryDetails = storyItems.map { it.toDomain() },
        expired = expired,
    )
