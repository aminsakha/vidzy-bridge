package ir.kidzyland.domain.models.challenge

data class ChallengeQuestion(
    val id: Long,
    val title: String,
    val type: QuestionType,
    val order: Int,
    val config: Config? = null,
    val options: List<FormOption>? = null
)
