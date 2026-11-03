package ir.kidzyland.story.feature.challenge.questions.model

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.challenge.ChallengeAnswerItem

sealed interface AnswerDraft {
    data class Text(val value: String) : AnswerDraft

    data class Choice(val optionIds: Set<Long>) : AnswerDraft

    data class File(
        val uri: String,
        val isRecordedAudio: Boolean = false,
        val name: String = "",
        val hash: String? = null,
        val status: UploadStatus = UploadStatus.Cancelled,
        val progress: Int = 0,
        val error: UiText? = null,
    ) : AnswerDraft

    enum class UploadStatus { Loading, Success, Error, Cancelled }
}

internal fun AnswerDraft.toDomain(questionId: Long): List<ChallengeAnswerItem> =
    when (this) {
        is AnswerDraft.Text -> listOf(value)
        is AnswerDraft.Choice -> optionIds.map(Long::toString)
        is AnswerDraft.File -> listOfNotNull(hash?.takeIf(String::isNotBlank))
    }.map { ChallengeAnswerItem(questionId, it) }

data class AudioRecording(
    val phase: Phase = Phase.Ready,
    val uri: String? = null,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val amplitudes: List<Float> = emptyList(),
    val isPlaying: Boolean = false,
    val isBusy: Boolean = false,
) {
    enum class Phase { Ready, Recording, Review }
}
