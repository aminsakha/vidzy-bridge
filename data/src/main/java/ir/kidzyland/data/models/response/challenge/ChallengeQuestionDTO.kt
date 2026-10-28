package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.QuestionType

data class ChallengeQuestionDTO(
    val id: Long,
    val title: String,
    val type: String,
    val config: ConfigDTO? = null,
    val validator: ValidatorDTO? = null,
    val options: List<QuestionOptionDTO>? = null,
)

internal fun ChallengeQuestionDTO.toDomain(imageBaseUrl: String): ChallengeQuestion? {
    val questionType = when (type) {
        "TEXT_BOX" -> QuestionType.TEXT_BOX
        "TEXT_AREA" -> QuestionType.TEXT_AREA
        "RADIO" -> QuestionType.RADIO
        "CHECK_BOX" -> QuestionType.CHECK_BOX
        "IMAGE_CHOICE" -> QuestionType.IMAGE_CHOICE
        "FILE" -> QuestionType.FILE
        else -> QuestionType.NONE
    }
    val rules = validator.toDomain(questionType)
    if (questionType == QuestionType.TEXT_BOX || questionType == QuestionType.TEXT_AREA) {
        val maximum = rules?.maxLength ?: return null
        val minimum = rules.minLength ?: 0
        if (maximum <= 0 || minimum !in 0..maximum ||
            rules.regex?.takeIf(String::isNotBlank)?.let { runCatching { Regex(it) }.isFailure } == true
        ) return null
    }
    return ChallengeQuestion(
        id = id,
        title = title,
        type = questionType,
        imageUrl = config?.imageUrl.toImageUrl(imageBaseUrl),
        maxFileSize = config?.maxFileSize,
        limitFileSize = config?.limitFileSize,
        validator = rules,
        options = options?.map { it.toDomain(id) },
    )
}
