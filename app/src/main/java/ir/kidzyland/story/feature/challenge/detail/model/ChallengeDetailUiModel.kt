package ir.kidzyland.story.feature.challenge.detail.model

import android.icu.text.SimpleDateFormat
import android.icu.util.ULocale
import ir.kidzyland.domain.models.challenge.Challenge
import java.net.URI
import java.util.Date

enum class ChallengeDetailStatus { Upcoming, Active, Participated, Ended }

data class ChallengeDetailUiModel(
    val title: String = "",
    val rules: String = "",
    val prize: String = "",
    val endDate: String = "",
    val announcementDate: String = "",
    val startsAt: Long = 0L,
    val status: ChallengeDetailStatus = ChallengeDetailStatus.Upcoming,
    val showWinners: Boolean = false,
    val winnersUrl: String? = null,
    val stories: List<ChallengeStoryUiModel> = emptyList(),
)

data class ChallengeStoryUiModel(val id: Long, val title: String, val imageUrl: String?)

internal fun Challenge.toPresentation(hasParticipated: Boolean): ChallengeDetailUiModel {
    val dateFormat = SimpleDateFormat("d MMMM", ULocale("fa_IR@calendar=persian"))
    return ChallengeDetailUiModel(
        title = name.orEmpty(),
        rules = termsAndConditions.orEmpty(),
        prize = prize.orEmpty(),
        endDate = if (toDateTime > 0L) dateFormat.format(Date(toDateTime)) else "",
        announcementDate = if (winnersAnnouncementDateTime > 0L) {
            dateFormat.format(Date(winnersAnnouncementDateTime))
        } else "",
        startsAt = fromDateTime,
        status = when {
            expired -> ChallengeDetailStatus.Ended
            hasParticipated -> ChallengeDetailStatus.Participated
            started || (fromDateTime > 0L && System.currentTimeMillis() >= fromDateTime) -> ChallengeDetailStatus.Active
            else -> ChallengeDetailStatus.Upcoming
        },
        showWinners = showWinners,
        winnersUrl = winnersPageUrl?.trim()?.let { url ->
            runCatching {
                val uri = URI(url)
                url.takeIf {
                    uri.scheme?.lowercase() in setOf("https", "http") && !uri.host.isNullOrBlank() &&
                        uri.rawUserInfo == null && (uri.port == -1 || uri.port in 1..65535) && url.none(Char::isISOControl)
                }
            }.getOrNull()
        },
        stories = challengeStoryDetails.mapNotNull { story ->
            story.entityId.toLongOrNull()?.takeIf { it > 0L }?.let { id ->
                ChallengeStoryUiModel(id, story.name.orEmpty(), story.imageHash)
            }
        },
    )
}
