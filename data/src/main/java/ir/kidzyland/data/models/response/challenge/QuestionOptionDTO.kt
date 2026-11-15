package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.util.toImageUrl

data class QuestionOptionDTO(
    val id: Long?,
    val title: String?,
    val type: String?,
    val order: Int,
    val config: ConfigDTO? = null,
)

internal fun QuestionOptionDTO.toDomain(
    questionId: Long,
    imageBaseUrl: String? = null,
): QuestionOption {
    return QuestionOption(
        id = requireNotNull(id),
        title = title.orEmpty(),
        type = type.orEmpty(),
        order = order,
        imageUrl =
            if (imageBaseUrl != null) config?.imageUrl.toImageUrl(imageBaseUrl)
            else config?.imageUrl,
        maxFileSize = config?.maxFileSize,
        limitFileSize = config?.limitFileSize,
        questionId = questionId,
    )
}
