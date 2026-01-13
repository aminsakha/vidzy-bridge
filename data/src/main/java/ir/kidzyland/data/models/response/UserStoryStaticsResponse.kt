package ir.kidzyland.data.models.response


data class UserStoryStaticsResponse(val entity: StaticsFieldsItem?)

data class StaticsFieldsItem(
    val storyIds: List<Long?>,
    val totalReadCount: Int
)
