package ir.vidzy.app.model

import ir.vidzy.domain.model.*

data class ChallengeQuestionUiModel(
    val id: Long,
    val title: String,
    val type: QuestionOptionUiModel,
    val imageUrl: String? = null,
    val options: List<FormOptionUiModel>? = null,
    val validator: ChallengeQuestionValidator? = null,
)

internal fun ChallengeQuestion.toPresentation(): ChallengeQuestionUiModel =
    ChallengeQuestionUiModel(
        id = id,
        title = title,
        type =
            when (type) {
                ChallengeQuestionType.TEXT_BOX -> QuestionOptionUiModel.TextBox
                ChallengeQuestionType.TEXT_AREA -> QuestionOptionUiModel.TextArea
                ChallengeQuestionType.RADIO -> QuestionOptionUiModel.Radio
                ChallengeQuestionType.CHECK_BOX -> QuestionOptionUiModel.ChackBox
                ChallengeQuestionType.IMAGE_CHOICE -> QuestionOptionUiModel.ImageChoice
                else -> QuestionOptionUiModel.None
            },
        imageUrl = imageUrl,
        options = options?.map { it.toPresentation(type, id) },
        validator = validator,
    )

internal fun QuestionOptionUiModel.questionOptionToString(): String =
    when (this) {
        QuestionOptionUiModel.ChackBox,
        QuestionOptionUiModel.ImageChoice,
        QuestionOptionUiModel.Radio -> "multiple_choice"
        QuestionOptionUiModel.None -> "none"
        QuestionOptionUiModel.TextArea,
        QuestionOptionUiModel.TextBox -> "text"
    }
