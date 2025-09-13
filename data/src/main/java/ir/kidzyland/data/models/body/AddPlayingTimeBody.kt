package ir.kidzyland.data.models.body

data class AddPlayingTimeBody(
    val storyId: Long,
    val storyName: String,
    val startTime: Timestamp,
    val endTime: Timestamp,
    val storyDurationTime: Long
)

data class Timestamp(val seconds: Long, val nanos: Long)