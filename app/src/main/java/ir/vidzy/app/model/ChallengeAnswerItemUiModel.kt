package ir.vidzy.app.model

import ir.vidzy.domain.model.ChallengeQuestionAnswer

data class ChallengeAnswerItemUiModel(
    val questionId: Long,
    val answer: String
)

internal fun ChallengeAnswerItemUiModel.toDomain(): ChallengeQuestionAnswer =
    ChallengeQuestionAnswer(
        questionId = questionId,
        answer = answer
    )
