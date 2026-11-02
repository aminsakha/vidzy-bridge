package ir.kidzyland.story.feature.challenge.questions.model

import androidx.compose.runtime.Immutable
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.models.challenge.QuestionType

@Immutable
data class ChallengeQuestionUiModel(
    val id: Long,
    val title: String,
    val type: QuestionType,
    val imageUrl: String? = null,
    val validator: ChallengeQuestionValidator? = null,
    val options: List<QuestionOption> = emptyList(),
    val fileType: String = "ALL",
    val maxFileSizeBytes: Long = ChallengeQuestion.DEFAULT_MAX_FILE_SIZE_BYTES,
) {
    val maxLength: Int
        get() = validator?.maxLength ?: 0

    val fileMimeTypes: List<String>
        get() = when (fileType) {
            "IMAGE" -> listOf("image/*")
            "MEDIA" -> listOf("audio/*")
            "DOCUMENT" -> listOf("application/*", "text/*")
            else -> listOf("*/*")
        }
}

internal fun ChallengeQuestion.toPresentation(): ChallengeQuestionUiModel =
    ChallengeQuestionUiModel(id, title, questionType, imageUrl, validator, options.orEmpty(), fileType, maxFileSizeBytes)

internal fun formatFileSizeMegabytes(sizeBytes: Long): String =
    (sizeBytes / (1024.0 * 1024)).toString().removeSuffix(".0")
