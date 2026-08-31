package ir.kidzyland.story.model.challenge

import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.models.challenge.QuestionType

data class FormOptionUiModel(
    val id: Long,
    val questionId: Long,
    val title: String,
    val type: QuestionOptionUiModel,
    val order: Int,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
)

internal fun QuestionOption.toPresentation(
    questionType: QuestionType,
    questionId: Long,
): FormOptionUiModel =
    FormOptionUiModel(
        id = id,
        title = title,
        type =
            when (questionType) {
                QuestionType.TEXT_BOX -> QuestionOptionUiModel.TextBox
                QuestionType.TEXT_AREA -> QuestionOptionUiModel.TextArea
                QuestionType.RADIO -> QuestionOptionUiModel.Radio
                QuestionType.CHECK_BOX -> QuestionOptionUiModel.ChackBox
                QuestionType.IMAGE_CHOICE -> QuestionOptionUiModel.ImageChoice
                QuestionType.FILE -> QuestionOptionUiModel.File
                else -> QuestionOptionUiModel.None
            },
        order = order,
        imageUrl = imageUrl,
        maxFileSize = maxFileSize,
        limitFileSize = limitFileSize,
        questionId = questionId,
    )
