package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ChallengeQuestionValidator

data class ValidatorDto(
    val regex: String? = null,
    val maxLength: Int? = null,
    val minLength: Int? = null
)

internal fun ValidatorDto.toDomain(): ChallengeQuestionValidator = ChallengeQuestionValidator(
    regex = regex,
    maxLength = maxLength,
    minLength = minLength
)
