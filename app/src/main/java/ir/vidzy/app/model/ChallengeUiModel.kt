package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeDisplayType
import kotlinx.parcelize.Parcelize

@Parcelize
data class ChallengeUiModel(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    val targetProducts: List<TargetProductUiModel>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?,
    val displayType: ChallengeDisplayType,
) : Parcelable

internal fun Challenge.toPresentation(): ChallengeUiModel =
    ChallengeUiModel(
        entityId = entityId,
        name = name,
        termsAndConditions = termsAndConditions,
        fromDateTime = fromDateTime,
        toDateTime = toDateTime,
        winnersPageUrl = winnersPageUrl,
        backgroundImage = backgroundImage,
        winnersAnnouncementDateTime = winnersAnnouncementDateTime,
        prize = prize,
        targetProducts = challengeVideos.map { it.toPresentation() },
        expired = expired,
        displayType = displayType,
    )
