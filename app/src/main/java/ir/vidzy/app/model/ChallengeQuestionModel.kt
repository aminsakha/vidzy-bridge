package ir.vidzy.app.model

data class ChallengeQuestionModel(
    val id: Long,
    val title: String,
    val type: QuestionOptionModel,
    val imageUrl: String? = null,
    val options: List<FormOptionModel>? = null
)

data class FormOptionModel(
    val id: Long,
    val title: String,
    val type: QuestionOptionModel,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
)

sealed class QuestionOptionModel {
    data object None : QuestionOptionModel()
    data object TextBox : QuestionOptionModel()
    data object TextArea : QuestionOptionModel()
    data object Radio : QuestionOptionModel()
    data object ChackBox : QuestionOptionModel()
    data object ImageChoice : QuestionOptionModel()
}