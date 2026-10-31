package ir.kidzyland.domain.models.challenge

data class ChallengeQuestion(
    val id: Long,
    val title: String,
    val type: QuestionType,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val validator: ChallengeQuestionValidator? = null,
    val options: List<QuestionOption>? = null,
) {
    val maxLength: Int
        get() = validator?.maxLength ?: 0

    val isValid: Boolean
        get() =
            id > 0L &&
                when (type) {
                    QuestionType.TEXT_BOX,
                    QuestionType.TEXT_AREA ->
                        options.orEmpty().size <= 1 &&
                            maxLength > 0 &&
                            (validator?.minLength ?: 0) in 0..maxLength &&
                            validator?.regex?.takeIf(String::isNotBlank)?.let {
                                runCatching { Regex(it) }.isSuccess
                            } != false
                    QuestionType.RADIO,
                    QuestionType.CHECK_BOX,
                    QuestionType.IMAGE_CHOICE ->
                        !options.isNullOrEmpty() &&
                            options.map { it.id }.distinct().size == options.size
                    else -> true
                }
}
