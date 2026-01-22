package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.body.RateStoryBody
import ir.kidzyland.domain.models.RateStory

internal fun RateStory.toBody() : RateStoryBody {
    return RateStoryBody(
        storyId = storyId,
        rateValue = rateValue
    )
}