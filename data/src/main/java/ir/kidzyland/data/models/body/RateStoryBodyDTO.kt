package ir.kidzyland.data.models.body

import ir.kidzyland.domain.models.story.RateStory

data class RateStoryBodyDTO(
    val storyId: Int,
    val rateValue: Int
)

internal fun RateStory.toBody(): RateStoryBodyDTO {
    return RateStoryBodyDTO(
        storyId = storyId,
        rateValue = rateValue
    )
}