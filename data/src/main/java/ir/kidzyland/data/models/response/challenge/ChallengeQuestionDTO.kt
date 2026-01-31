package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.QuestionType

data class ChallengeQuestionDTO(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: ConfigDTO? = null,
    val options: List<FormOptionDTO>? = null
)

internal fun ChallengeQuestionDTO.toDomain(): ChallengeQuestion = ChallengeQuestion(
    id = id,
    title = title,
    type = when (type) {
        "TEXT_BOX" -> QuestionType.TEXT_BOX
        "TEXT_AREA" -> QuestionType.TEXT_AREA
        "RADIO" -> QuestionType.RADIO
        "CHECK_BOX" -> QuestionType.CHECK_BOX
        "IMAGE_CHOICE" -> QuestionType.IMAGE_CHOICE
        "FILE" -> QuestionType.FILE
        else -> QuestionType.NONE
    },
    order = order,
    config = config?.toDomain(),
    options = options?.map { it.toDomain() }
)
