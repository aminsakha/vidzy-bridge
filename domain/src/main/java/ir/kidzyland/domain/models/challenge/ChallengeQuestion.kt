package ir.kidzyland.domain.models.challenge

data class ChallengeQuestion(
    val id: Long,
    val title: String,
    val type: QuestionType,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val validator: ChallengeQuestionValidator? = null,
    val options: List<QuestionOption>? = null,
)
