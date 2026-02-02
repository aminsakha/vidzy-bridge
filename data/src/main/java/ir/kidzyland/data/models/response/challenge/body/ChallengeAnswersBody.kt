package ir.kidzyland.data.models.response.challenge.body

import ir.kidzyland.domain.models.challenge.ChallengeAnswer

data class ChallengeAnswersBody(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItemBody>
)

internal fun ChallengeAnswer.toBody(): ChallengeAnswersBody = ChallengeAnswersBody(
    challengeEntityId = challengeEntityId,
    answers = answers.map { it.toBody() }
)
