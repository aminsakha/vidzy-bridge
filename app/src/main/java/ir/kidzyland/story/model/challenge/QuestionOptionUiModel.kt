package ir.kidzyland.story.model.challenge

sealed class QuestionOptionUiModel {
    data object None : QuestionOptionUiModel()

    data object TextBox : QuestionOptionUiModel()

    data object TextArea : QuestionOptionUiModel()

    data object Radio : QuestionOptionUiModel()

    data object ChackBox : QuestionOptionUiModel()

    data object ImageChoice : QuestionOptionUiModel()

    data object File : QuestionOptionUiModel()
}
