package ir.kidzyland.story.feature.challenge.questions.model

import ir.kidzyland.domain.models.challenge.ChallengeAnswerItem

sealed interface AnswerDraft {
    data class Text(val value: String) : AnswerDraft

    data class Choice(val optionIds: Set<Long>) : AnswerDraft
}

internal fun AnswerDraft.toDomain(questionId: Long): List<ChallengeAnswerItem> =
    when (this) {
        is AnswerDraft.Text -> listOf(value)
        is AnswerDraft.Choice -> optionIds.map(Long::toString)
    }.map { ChallengeAnswerItem(questionId, it) }
