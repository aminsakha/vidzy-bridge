package ir.kidzyland.story.model.challenge

import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.QuestionType

data class ChallengeQuestionUiModel(
    val id: Long,
    val title: String,
    val type: QuestionOptionUiModel,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val options: List<FormOptionUiModel>? = null,
)

internal fun ChallengeQuestion.toPresentation(): ChallengeQuestionUiModel =
    ChallengeQuestionUiModel(
        id = id,
        title = title,
        type =
            when (type) {
                QuestionType.TEXT_BOX -> QuestionOptionUiModel.TextBox
                QuestionType.TEXT_AREA -> QuestionOptionUiModel.TextArea
                QuestionType.RADIO -> QuestionOptionUiModel.Radio
                QuestionType.CHECK_BOX -> QuestionOptionUiModel.ChackBox
                QuestionType.IMAGE_CHOICE -> QuestionOptionUiModel.ImageChoice
                QuestionType.FILE -> QuestionOptionUiModel.File
                else -> QuestionOptionUiModel.None
            },
        imageUrl = imageUrl,
        maxFileSize = maxFileSize,
        limitFileSize = limitFileSize,
        options = options?.map { it.toPresentation(type, id) },
    )

internal fun QuestionOptionUiModel.questionTypeToString(): String =
    when (this) {
        QuestionOptionUiModel.ChackBox -> "chack_box"
        QuestionOptionUiModel.ImageChoice -> "Image_choice"
        QuestionOptionUiModel.Radio -> "radio"
        QuestionOptionUiModel.TextArea -> "text_area"
        QuestionOptionUiModel.TextBox -> "text_box"
        QuestionOptionUiModel.File -> "file"
        QuestionOptionUiModel.None -> "none"
    }
