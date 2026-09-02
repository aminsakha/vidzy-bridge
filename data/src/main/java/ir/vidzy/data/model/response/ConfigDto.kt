package ir.vidzy.data.model.response

data class ConfigDto(
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val helper: String? = null,
)
