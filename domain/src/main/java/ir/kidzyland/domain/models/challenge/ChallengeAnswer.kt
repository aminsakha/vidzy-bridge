package ir.kidzyland.domain.models.challenge

data class ChallengeAnswer(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItem>,
    val mobile: String,
)
