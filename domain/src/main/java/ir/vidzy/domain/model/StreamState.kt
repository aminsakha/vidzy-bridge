package ir.vidzy.domain.model

data class StreamState(
    val streamType: StreamType,
    val quality: String,
    val segmentStatus: String
)

enum class StreamType() {
    MPEG_DASH,
    HLS
}
