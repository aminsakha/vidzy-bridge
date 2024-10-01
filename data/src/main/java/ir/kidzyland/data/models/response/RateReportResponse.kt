package ir.kidzyland.data.models.response

import com.google.gson.annotations.SerializedName

data class RateReportResponse(
    val entity: StoryRate
)

data class StoryRate(
    val storyId: Int,
    val totalRatings: Int,
    val averageRating: Float,
    val ratingsBreakdown: RatingsBreakdown
)

data class RatingsBreakdown(
    @SerializedName("1")
    val one: Int,
    @SerializedName("2")
    val two: Int,
    @SerializedName("3")
    val three: Int,
    @SerializedName("4")
    val four: Int,
    @SerializedName("5")
    val five: Int
)


