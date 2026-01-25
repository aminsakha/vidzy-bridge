package ir.kidzyland.story.model

import ir.kidzyland.domain.models.ChallengeAnswer
import ir.kidzyland.domain.models.ChallengeAnswerItem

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