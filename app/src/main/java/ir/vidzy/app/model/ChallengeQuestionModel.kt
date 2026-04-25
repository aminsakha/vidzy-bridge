package ir.vidzy.app.model

data class ChallengeQuestionModel(
    val id: Long,
    val title: String,
    val type: QuestionOptionModel,
    val order: Int,
    val config: ConfigModel? = null,
    val options: List<FormOptionModel>? = null
)

data class FormOptionModel(
    val id: Long,
    val questionId: Long,
    val title: String,
    val type: QuestionOptionModel,
    val order: Int,
    val config: ConfigModel? = null
)

data class ConfigModel(
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val helper: String? = null
)


sealed class QuestionOptionModel {
    data object None : QuestionOptionModel()
    data object TextBox : QuestionOptionModel()
    data object TextArea : QuestionOptionModel()
    data object Radio : QuestionOptionModel()
    data object ChackBox : QuestionOptionModel()
    data object ImageChoice : QuestionOptionModel()
}

internal fun QuestionOptionModel.questionTypeToString(): String = when(this) {
    QuestionOptionModel.ChackBox -> "chack_box"
    QuestionOptionModel.ImageChoice -> "Image_choice"
    QuestionOptionModel.Radio -> "radio"
    QuestionOptionModel.TextArea -> "text_area"
    QuestionOptionModel.TextBox -> "text_box"
    QuestionOptionModel.None -> "none"
}