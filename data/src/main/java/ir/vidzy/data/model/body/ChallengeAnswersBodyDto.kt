package ir.vidzy.data.model.body

import ir.vidzy.domain.model.ChallengeAnswer
import ir.vidzy.domain.model.ChallengeAnswerItem

data class ChallengeAnswersBodyDto(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswersItemBodyDto>
)

data class ChallengeAnswersItemBodyDto(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswer.toBody(): ChallengeAnswersBodyDto = ChallengeAnswersBodyDto(
    challengeEntityId = challengeEntityId,
    answers = answers.map { it.toBody() }
)

internal fun ChallengeAnswerItem.toBody(): ChallengeAnswersItemBodyDto = ChallengeAnswersItemBodyDto(
    questionId = questionId,
    answer = answer
)
