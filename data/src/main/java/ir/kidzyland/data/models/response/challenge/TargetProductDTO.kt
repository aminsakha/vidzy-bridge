package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.TargetProduct

data class TargetProductDTO(
    val entityId: String,
    val name: String?,
    val previewImage: String?
)

internal fun TargetProductDTO.toDomain(): TargetProduct = TargetProduct(
    entityId = entityId,
    name = name,
    imageHash = previewImage
)
