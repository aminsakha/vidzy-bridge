package ir.kidzyland.data.models.response.challenge

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.util.toImageUrl

data class ChallengeDTO(
    val entityId: Long?,
    val name: String?,
    val termsAndConditions: String?,
    @SerializedName("targetProducts") val storyItems: List<ChallengeStoryDetailsDTO?>? = null,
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

internal fun ChallengeDTO.toDomain(imageBaseUrl: String): Challenge {
    return Challenge(
        entityId = entityId ?: 0,
        name = name,
        termsAndConditions = termsAndConditions,
        fromDateTime = fromDateTime,
        toDateTime = toDateTime,
        winnersPageUrl = winnersPageUrl,
        backgroundImage = backgroundImage.toImageUrl(imageBaseUrl),
        backgroundImageRectangular = backgroundImageRectangular.toImageUrl(imageBaseUrl),
        winnersAnnouncementDateTime = winnersAnnouncementDateTime,
        prize = prize,
        challengeStoryDetails = storyItems.orEmpty().mapNotNull { it?.toDomain(imageBaseUrl) },
        expired = expired,
        showWinners = showWinners,
        started = started,
    )
}
