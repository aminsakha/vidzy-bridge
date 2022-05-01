package ir.vidzy.data.model.response

data class StreamItem(
    val consumLink: String,
    val produceLink: String,
    val manifest: String,
    val videoHash: String,
)