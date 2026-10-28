package ir.kidzyland.story.feature.challenge.questions.model

import androidx.compose.runtime.Immutable
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.DEFAULT_TEXT_AREA_MAX_LENGTH
import ir.kidzyland.domain.models.challenge.DEFAULT_TEXT_BOX_MAX_LENGTH
import ir.kidzyland.domain.models.challenge.QuestionType

@Immutable
data class ChallengeQuestionUiModel(
    val id: Long,
    val title: String,
    val type: QuestionType,
    val imageUrl: String? = null,
    val validator: ChallengeQuestionValidator? = null,
) {
    val maxLength: Int
        get() = validator?.maxLength ?: when (type) {
            QuestionType.TEXT_BOX -> DEFAULT_TEXT_BOX_MAX_LENGTH
            QuestionType.TEXT_AREA -> DEFAULT_TEXT_AREA_MAX_LENGTH
            else -> 0
        }
}

internal fun ChallengeQuestion.toPresentation(): ChallengeQuestionUiModel? {
    val question = ChallengeQuestionUiModel(id, title, type, imageUrl, validator)
    val maximum = question.maxLength
    val minimum = validator?.minLength ?: 0
    if (id <= 0L || type !in setOf(QuestionType.TEXT_BOX, QuestionType.TEXT_AREA) ||
        options.orEmpty().size > 1 || maximum <= 0 || minimum !in 0..maximum ||
        validator?.regex?.takeIf(String::isNotBlank)?.let { runCatching { Regex(it) }.isFailure } == true
    ) return null

    return question
}
