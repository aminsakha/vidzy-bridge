package ir.vidzy.app.model

import ir.vidzy.domain.model.ChallengeSubmission

data class ChallengeAnswerUiModel(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItemUiModel>,
)

internal fun ChallengeAnswerUiModel.toDomain(): ChallengeSubmission =
    ChallengeSubmission(
        challengeEntityId = challengeEntityId,
        answers = answers.map { it.toDomain() },
    )
