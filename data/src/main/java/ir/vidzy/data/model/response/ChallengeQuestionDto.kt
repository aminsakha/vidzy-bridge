package ir.vidzy.data.model.response

data class ChallengeQuestionResponseDto(
    val displayType: String,
    val questions: List<ChallengeQuestionDto>
)

data class ChallengeQuestionDto(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: ConfigDto? = null,
    val options: List<FormOptionDto>? = null
)

data class FormOptionDto(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: ConfigDto? = null
)

data class ConfigDto(
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val helper: String? = null
)