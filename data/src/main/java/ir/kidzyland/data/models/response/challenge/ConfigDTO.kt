package ir.kidzyland.data.models.response.challenge

data class ConfigDTO(
    val acceptType: String? = null,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
)
