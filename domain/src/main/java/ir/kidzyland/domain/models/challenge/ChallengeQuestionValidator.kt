package ir.kidzyland.domain.models.challenge

data class ChallengeQuestionValidator(
    val regex: String? = null,
    val maxLength: Int? = null,
    val minLength: Int? = null,
)
