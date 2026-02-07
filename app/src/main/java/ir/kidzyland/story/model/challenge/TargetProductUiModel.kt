package ir.kidzyland.story.model.challenge

import android.os.Parcelable
import ir.kidzyland.domain.models.challenge.ChallengeStoryDetails
import kotlinx.parcelize.Parcelize

@Parcelize
data class TargetProductUiModel(
    val entityId: String,
    val name: String?,
    val imageHash: String?
) : Parcelable

internal fun ChallengeStoryDetails.toPresentation(): TargetProductUiModel = TargetProductUiModel(
    entityId = entityId,
    name = name,
    imageHash = imageHash
)
