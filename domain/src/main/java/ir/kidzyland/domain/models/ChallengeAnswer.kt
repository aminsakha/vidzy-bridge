package ir.kidzyland.domain.models

data class ChallengeAnswer(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItem>
)

data class ChallengeAnswerItem(
    val questionId: Long,
    val answer: String
)