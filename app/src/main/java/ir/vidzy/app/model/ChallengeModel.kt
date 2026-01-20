package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.ChallengeDisplayType
import kotlinx.parcelize.Parcelize

@Parcelize
data class ChallengeModel(
    val entityId: Long,
    val name: String?,
    val termsAndConditions: String?,
    val targetProducts: List<TargetProductModel>,
    val fromDateTime: Long,
    val toDateTime: Long,
    val winnersPageUrl: String?,
    val backgroundImage: String?,
    val winnersAnnouncementDateTime: Long,
    val expired: Boolean,
    val prize: String?,
    val displayType: ChallengeDisplayType
) : Parcelable

@Parcelize
data class TargetProductModel(
    val entityId: String,
    val name: String?,
    val imageHash: String?
) : Parcelable