package ir.kidzyland.data.models.response.challenge.body

import ir.kidzyland.domain.models.challenge.ChallengeAnswerItem

data class ChallengeAnswerItemBodyDTO(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswerItem.toBody(): ChallengeAnswerItemBodyDTO = ChallengeAnswerItemBodyDTO(
    questionId = questionId,
    answer = answer
)
