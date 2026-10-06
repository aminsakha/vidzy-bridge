package ir.vidzy.domain.model

data class ChallengeSubmission(
    val challengeEntityId: Long,
    val answers: List<ChallengeQuestionAnswer>,
    val mobile: String = "",
)
