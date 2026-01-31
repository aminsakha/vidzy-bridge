package ir.kidzyland.data.models.response.challenge.body

import ir.kidzyland.domain.models.challenge.ChallengeAnswer

data class ChallengeAnswersBodyDTO(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItemBodyDTO>
)

internal fun ChallengeAnswer.toBody(): ChallengeAnswersBodyDTO = ChallengeAnswersBodyDTO(
    challengeEntityId = challengeEntityId,
    answers = answers.map { it.toBody() }
)
