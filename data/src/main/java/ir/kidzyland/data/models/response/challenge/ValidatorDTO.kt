package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator

data class ValidatorDTO(
    val regex: String? = null,
    val maxLength: Int? = null,
    val minLength: Int? = null,
)

internal fun ValidatorDTO.toDomain(): ChallengeQuestionValidator =
    ChallengeQuestionValidator(
        regex = regex,
        maxLength = maxLength,
        minLength = minLength,
    )
