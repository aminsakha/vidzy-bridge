package ir.kidzyland.domain.models.challenge

data class QuestionOption(
    val id: Long,
    val questionId: Long,
    val title: String,
    val type: String,
    val order: Int,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val helper: String? = null,
)
