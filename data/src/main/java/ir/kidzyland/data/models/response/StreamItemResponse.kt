package ir.kidzyland.data.models.response

data class StreamItemResponse(
    val content: String,
    val progressiveLink: String?,
    val size: Long,
)