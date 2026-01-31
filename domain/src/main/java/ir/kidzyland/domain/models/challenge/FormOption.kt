package ir.kidzyland.domain.models.challenge

data class FormOption(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: Config? = null
)
