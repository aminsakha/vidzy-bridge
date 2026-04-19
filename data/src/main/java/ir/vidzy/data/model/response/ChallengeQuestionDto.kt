package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.ChallengeQuestionType

data class ChallengeQuestionDto(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: ConfigDto? = null,
    val options: List<FormOptionDto>? = null,
    val validator: ValidatorDto? = null,
)

internal fun ChallengeQuestionDto.toDomain(): ChallengeQuestion =
    ChallengeQuestion(
        id = id,
        title = title,
        type =
            when (type) {
                "TEXT_BOX" -> ChallengeQuestionType.TEXT_BOX
                "TEXT_AREA" -> ChallengeQuestionType.TEXT_AREA
                "RADIO" -> ChallengeQuestionType.RADIO
                "CHECK_BOX" -> ChallengeQuestionType.CHECK_BOX
                "IMAGE_CHOICE" -> ChallengeQuestionType.IMAGE_CHOICE
                "FILE" -> ChallengeQuestionType.FILE
                else -> ChallengeQuestionType.NONE
            },
        imageUrl = config?.imageUrl,
        options = options?.map { it.toDomain() },
        validator = validator?.toDomain(),
    )
