package ir.vidzy.data.model.body

import ir.vidzy.domain.model.ChallengeSubmission

data class ChallengeAnswersBody(
    val challengeEntityId: Long,
    val answers: List<ChallengeAnswersItemBody>,
    val mobile: String,
)

internal fun ChallengeSubmission.toBody(): ChallengeAnswersBody =
    ChallengeAnswersBody(
        challengeEntityId = challengeEntityId,
        answers = answers.map { it.toBody() },
        mobile = mobile,
    )
