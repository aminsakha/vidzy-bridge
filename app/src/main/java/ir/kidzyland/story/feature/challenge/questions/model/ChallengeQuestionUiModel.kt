package ir.kidzyland.story.feature.challenge.questions.model

import androidx.compose.runtime.Immutable
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.models.challenge.QuestionType

@Immutable
data class ChallengeQuestionUiModel(
    val id: Long,
    val title: String,
    val type: QuestionType,
    val imageUrl: String? = null,
    val validator: ChallengeQuestionValidator? = null,
    val options: List<QuestionOption> = emptyList(),
) {
    val maxLength: Int
        get() = validator?.maxLength ?: 0
}

internal fun ChallengeQuestion.toPresentation(): ChallengeQuestionUiModel =
    ChallengeQuestionUiModel(id, title, type, imageUrl, validator, options.orEmpty())
