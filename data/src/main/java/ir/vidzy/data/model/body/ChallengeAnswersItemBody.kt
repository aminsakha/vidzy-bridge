package ir.vidzy.data.model.body

import ir.vidzy.domain.model.ChallengeQuestionAnswer

data class ChallengeAnswersItemBody(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeQuestionAnswer.toBody(): ChallengeAnswersItemBody =
    ChallengeAnswersItemBody(
        questionId = questionId,
        answer = answer
    )
