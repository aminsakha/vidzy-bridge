package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.ChallengeStoryDetails
import ir.kidzyland.domain.util.toImageUrl

data class ChallengeStoryDetailsDTO(
    val entityId: String?,
    val name: String?,
    val previewImage: String?,
)

internal fun ChallengeStoryDetailsDTO.toDomain(imageBaseUrl: String): ChallengeStoryDetails? =
    entityId?.takeIf { it.toLongOrNull() != null }?.let {
        ChallengeStoryDetails(entityId = it, name = name, imageHash = previewImage.toImageUrl(imageBaseUrl))
    }
