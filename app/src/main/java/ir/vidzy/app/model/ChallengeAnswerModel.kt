package ir.vidzy.app.model

import ir.vidzy.domain.model.ChallengeResponse
import ir.vidzy.domain.model.ChallengeSubmission

data class ChallengeAnswerModel(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItemModel>
)

data class ChallengeAnswerItemModel(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswerModel.toDomain(): ChallengeSubmission = ChallengeSubmission(
    challengeEntityId = challengeEntityId,
    answers = answers.map { it.toDomain() }
)

internal fun ChallengeAnswerItemModel.toDomain(): ChallengeResponse = ChallengeResponse(
    questionId = questionId,
    answer = answer
)