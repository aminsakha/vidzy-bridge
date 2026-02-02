package ir.kidzyland.data.models.response.challenge.body

import ir.kidzyland.domain.models.challenge.ChallengeAnswerItem

data class ChallengeAnswerItemBody(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswerItem.toBody(): ChallengeAnswerItemBody = ChallengeAnswerItemBody(
    questionId = questionId,
    answer = answer
)
