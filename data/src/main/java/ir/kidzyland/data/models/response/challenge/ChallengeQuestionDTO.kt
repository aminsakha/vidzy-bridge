package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.domain.util.toImageUrl

data class ChallengeQuestionDTO(
    val id: Long?,
    val title: String?,
    val type: String?,
    val config: ConfigDTO? = null,
    val validator: ValidatorDTO? = null,
    val options: List<QuestionOptionDTO?>? = null,
)

internal fun ChallengeQuestionDTO.toDomain(imageBaseUrl: String): ChallengeQuestion {
    val questionId = requireNotNull(id)
    require(!title.isNullOrBlank())
    val questionType =
        when (type) {
            "TEXT_BOX" -> QuestionType.TEXT_BOX
            "TEXT_AREA" -> QuestionType.TEXT_AREA
            "RADIO" -> QuestionType.RADIO
            "CHECK_BOX" -> QuestionType.CHECK_BOX
            "IMAGE_CHOICE" -> QuestionType.IMAGE_CHOICE
            "FILE" -> QuestionType.FILE
            else -> QuestionType.NONE
        }
    val rules = validator.toDomain(questionType)
    return ChallengeQuestion(
        id = questionId,
        title = requireNotNull(title),
        questionType = questionType,
        imageUrl = config?.imageUrl.toImageUrl(imageBaseUrl),
        maxFileSize = config?.maxFileSize,
        limitFileSize = config?.limitFileSize,
        fileType = config?.acceptType?.uppercase(java.util.Locale.ROOT) ?: "ALL",
        validator = rules,
        options =
            options?.map {
                requireNotNull(it).toDomain(questionId, imageBaseUrl.takeIf { questionType == QuestionType.IMAGE_CHOICE })
            },
    )
}
