package ir.kidzyland.story.model.challenge

import android.os.Parcelable
import ir.kidzyland.domain.models.challenge.TargetProduct
import kotlinx.parcelize.Parcelize

@Parcelize
data class TargetProductUiModel(
    val entityId: String,
    val name: String?,
    val imageHash: String?
) : Parcelable

internal fun TargetProduct.toPresentation(): TargetProductUiModel = TargetProductUiModel(
    entityId = entityId,
    name = name,
    imageHash = imageHash
)
