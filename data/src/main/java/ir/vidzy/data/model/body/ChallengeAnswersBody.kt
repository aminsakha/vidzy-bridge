package ir.vidzy.data.model.body

import ir.vidzy.domain.model.ChallengeAnswer
import ir.vidzy.domain.model.ChallengeAnswerItem

data class ChallengeAnswersBody(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswersItemBody>
)

data class ChallengeAnswersItemBody(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswer.toBody(): ChallengeAnswersBody = ChallengeAnswersBody(
    challengeEntityId = challengeEntityId,
    answers = answers.map { it.toBody() }
)

internal fun ChallengeAnswerItem.toBody(): ChallengeAnswersItemBody = ChallengeAnswersItemBody(
    questionId = questionId,
    answer = answer
)
