package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.DEFAULT_TEXT_AREA_MAX_LENGTH
import ir.kidzyland.domain.models.challenge.DEFAULT_TEXT_BOX_MAX_LENGTH
import ir.kidzyland.domain.models.challenge.QuestionType

data class ValidatorDTO(
    val regex: String? = null,
    val maxLength: Int? = null,
    val minLength: Int? = null,
)

internal fun ValidatorDTO?.toDomain(type: QuestionType): ChallengeQuestionValidator? {
    val maximum = this?.maxLength ?: when (type) {
        QuestionType.TEXT_BOX -> DEFAULT_TEXT_BOX_MAX_LENGTH
        QuestionType.TEXT_AREA -> DEFAULT_TEXT_AREA_MAX_LENGTH
        else -> null
    }
    if (this == null && maximum == null) return null
    return ChallengeQuestionValidator(regex = this?.regex, maxLength = maximum, minLength = this?.minLength)
}
