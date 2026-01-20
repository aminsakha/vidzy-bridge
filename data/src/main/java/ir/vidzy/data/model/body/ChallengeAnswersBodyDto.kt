package ir.vidzy.data.model.body

import ir.vidzy.domain.model.ChallengeResponse
import ir.vidzy.domain.model.ChallengeSubmission

data class ChallengeAnswersBodyDto(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswersItemBodyDto>
)

data class ChallengeAnswersItemBodyDto(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeSubmission.toBody(): ChallengeAnswersBodyDto = ChallengeAnswersBodyDto(
    challengeEntityId = challengeEntityId,
    answers = answers.map { it.toBody() }
)

internal fun ChallengeResponse.toBody(): ChallengeAnswersItemBodyDto = ChallengeAnswersItemBodyDto(
    questionId = questionId,
    answer = answer
)
