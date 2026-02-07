package ir.kidzyland.domain.models.story

data class StoryRateReport (
    val storyId: Int,
    val totalRatings: Int,
    val averageRating: Float,
)
