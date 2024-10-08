package ir.kidzyland.domain.models

data class StoryRateReport (
    val storyId: Int,
    val totalRatings: Int,
    val averageRating: Float,
)