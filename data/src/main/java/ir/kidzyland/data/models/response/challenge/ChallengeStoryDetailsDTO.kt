package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.ChallengeStoryDetails

data class ChallengeStoryDetailsDTO(
    val entityId: String,
    val name: String?,
    val previewImage: String?,
)

internal fun ChallengeStoryDetailsDTO.toDomain(imageBaseUrl: String): ChallengeStoryDetails =
    ChallengeStoryDetails(entityId = entityId, name = name, imageHash = previewImage.toImageUrl(imageBaseUrl))
