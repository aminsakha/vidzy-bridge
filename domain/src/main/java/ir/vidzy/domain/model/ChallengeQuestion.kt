package ir.vidzy.domain.model

data class ChallengeQuestion(
    val id: Long,
    val title: String,
    val type: ChallengeQuestionType,
    val imageUrl: String? = null,
    val options: List<ChallengeOption>? = null,
    val validator: ChallengeQuestionValidator? = null,
)
