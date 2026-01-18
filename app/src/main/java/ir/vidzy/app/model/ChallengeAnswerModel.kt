package ir.vidzy.app.model

import ir.vidzy.domain.model.ChallengeAnswer
import ir.vidzy.domain.model.ChallengeAnswerItem

data class ChallengeAnswerModel(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItemModel>
)

data class ChallengeAnswerItemModel(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswerModel.toDomain(): ChallengeAnswer = ChallengeAnswer(
    challengeEntityId = challengeEntityId,
    answers = answers.map { it.toDomain() }
)

internal fun ChallengeAnswerItemModel.toDomain(): ChallengeAnswerItem = ChallengeAnswerItem(
    questionId = questionId,
    answer = answer
)