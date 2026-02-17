package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ChallengeVideo

data class TargetProductDto(
    val entityId: String,
    val name: String?,
    val imageHash: String?
)

internal fun TargetProductDto.toDomain(): ChallengeVideo = ChallengeVideo(
    entityId = entityId,
    name = name,
    imageHash = imageHash
)
