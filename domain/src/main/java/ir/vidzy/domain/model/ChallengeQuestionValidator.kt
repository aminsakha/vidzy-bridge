package ir.vidzy.domain.model

data class ChallengeQuestionValidator(
    val regex: String? = null,
    val maxLength: Int? = null,
    val minLength: Int? = null,
)
