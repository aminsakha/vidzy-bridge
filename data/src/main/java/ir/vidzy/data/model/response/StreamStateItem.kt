package ir.vidzy.data.model.response

data class StreamStateItem(
    val file: String,
    val segmentStatus: String,
    val streamType: String,
    val quality: String,
    val created: String,
    val updated: String
)
