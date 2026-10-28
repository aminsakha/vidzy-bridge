package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.DEFAULT_TEXT_AREA_MAX_LENGTH
import ir.kidzyland.domain.models.challenge.DEFAULT_TEXT_BOX_MAX_LENGTH
import ir.kidzyland.domain.models.challenge.QuestionType
import javax.inject.Inject

class ValidateChallengeAnswerUseCase @Inject constructor() {
    operator fun invoke(
        type: QuestionType,
        value: String,
        validator: ChallengeQuestionValidator?,
    ): Error? = when (type) {
        QuestionType.TEXT_BOX, QuestionType.TEXT_AREA -> {
            val maximum = validator?.maxLength ?: if (type == QuestionType.TEXT_BOX) {
                DEFAULT_TEXT_BOX_MAX_LENGTH
            } else DEFAULT_TEXT_AREA_MAX_LENGTH
            val minimum = validator?.minLength ?: 0
            val regex = validator?.regex?.takeIf(String::isNotBlank)
            when {
                maximum <= 0 || minimum < 0 || minimum > maximum -> Error.WrongFormat
                value.isBlank() -> Error.Empty
                value.length < minimum -> Error.NotEnough
                value.length > maximum -> Error.WrongFormat
                regex != null && !runCatching { Regex(regex).matches(value) }.getOrDefault(false) -> Error.WrongFormat
                else -> null
            }
        }
        else -> Error.WrongFormat
    }
}
