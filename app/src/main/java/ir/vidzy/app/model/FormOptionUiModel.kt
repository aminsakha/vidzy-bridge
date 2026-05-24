package ir.vidzy.app.model

import ir.vidzy.domain.model.ChallengeOption
import ir.vidzy.domain.model.ChallengeQuestionType

data class FormOptionUiModel(
    val id: Long,
    val questionId: Long,
    val title: String,
    val type: QuestionOptionUiModel,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
)

internal fun ChallengeOption.toPresentation(
    questionType: ChallengeQuestionType,
    questionId: Long,
): FormOptionUiModel =
    FormOptionUiModel(
        id = id,
        questionId = questionId,
        title = title,
        type =
            when (questionType) {
                ChallengeQuestionType.TEXT_BOX -> QuestionOptionUiModel.TextBox
                ChallengeQuestionType.TEXT_AREA -> QuestionOptionUiModel.TextArea
                ChallengeQuestionType.RADIO -> QuestionOptionUiModel.Radio
                ChallengeQuestionType.CHECK_BOX -> QuestionOptionUiModel.ChackBox
                ChallengeQuestionType.IMAGE_CHOICE -> QuestionOptionUiModel.ImageChoice
                else -> QuestionOptionUiModel.None
            },
        imageUrl = imageUrl,
        maxFileSize = maxFileSize,
        limitFileSize = limitFileSize,
    )
