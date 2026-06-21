package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.QuestionOption

data class QuestionOptionDTO(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: ConfigDTO? = null,
)

internal fun QuestionOptionDTO.toDomain(questionId: Long): QuestionOption =
    QuestionOption(
        id = id,
        title = title,
        type = type,
        order = order,
        imageUrl = config?.imageUrl,
        maxFileSize = config?.maxFileSize,
        limitFileSize = config?.limitFileSize,
        questionId = questionId,
    )
