package ir.kidzyland.story.model.challenge

import ir.kidzyland.domain.models.challenge.ChallengeAnswerItem

data class ChallengeAnswerItemUiModel(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswerItemUiModel.toDomain(): ChallengeAnswerItem = ChallengeAnswerItem(
    questionId = questionId,
    answer = answer
)
