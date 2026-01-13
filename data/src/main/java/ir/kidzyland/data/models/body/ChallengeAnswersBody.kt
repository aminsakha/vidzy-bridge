package ir.kidzyland.data.models.body

import ir.kidzyland.domain.models.ChallengeAnswer
import ir.kidzyland.domain.models.ChallengeAnswerItem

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
