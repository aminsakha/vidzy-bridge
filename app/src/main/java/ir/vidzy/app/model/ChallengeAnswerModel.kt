package ir.vidzy.app.model

import ir.vidzy.domain.model.ChallengeQuestionAnswer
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

internal fun ChallengeAnswerItemModel.toDomain(): ChallengeQuestionAnswer = ChallengeQuestionAnswer(
    questionId = questionId,
    answer = answer
)