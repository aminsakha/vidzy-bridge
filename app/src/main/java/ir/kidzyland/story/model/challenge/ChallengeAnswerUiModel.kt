package ir.kidzyland.story.model.challenge

import ir.kidzyland.domain.models.challenge.ChallengeAnswer

data class ChallengeAnswerUiModel(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswerItemUiModel>,
    val mobile: String,
)

internal fun ChallengeAnswerUiModel.toDomain(): ChallengeAnswer =
    ChallengeAnswer(
        challengeEntityId = challengeEntityId,
        answers = answers.map { it.toDomain() },
        mobile = mobile,
    )
