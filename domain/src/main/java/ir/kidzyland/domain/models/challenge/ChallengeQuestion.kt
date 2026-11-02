package ir.kidzyland.domain.models.challenge

data class ChallengeQuestion(
    val id: Long,
    val title: String,
    val questionType: QuestionType,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val validator: ChallengeQuestionValidator? = null,
    val options: List<QuestionOption>? = null,
    val fileType: String = "ALL",
) {
    val maxFileSizeBytes: Long
        get() = maxFileSize?.takeIf { it in 1..Long.MAX_VALUE / 1024 }?.times(1024)
            ?: DEFAULT_MAX_FILE_SIZE_BYTES

    val isValid: Boolean
        get() =
            id > 0L &&
                    when (questionType) {
                        QuestionType.TEXT_BOX,
                        QuestionType.TEXT_AREA ->
                            options.orEmpty().size <= 1 &&
                                    validator?.maxLength?.let { maximum ->
                                        maximum > 0 && (validator.minLength ?: 0) in 0..maximum
                                    } == true &&
                                    validator?.regex?.takeIf(String::isNotBlank)?.let {
                                        runCatching { Regex(it) }.isSuccess
                                    } != false

                        QuestionType.RADIO,
                        QuestionType.CHECK_BOX,
                        QuestionType.IMAGE_CHOICE ->
                            !options.isNullOrEmpty() &&
                                    options.map { it.id }.distinct().size == options.size

                        QuestionType.FILE -> fileType in listOf("IMAGE", "MEDIA", "DOCUMENT", "ALL")
                        else -> true
                    }
    companion object {
        const val DEFAULT_MAX_FILE_SIZE_BYTES = 15L * 1024 * 1024
    }
}
