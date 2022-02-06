package ir.kidzyland.story.model

data class StoryModel(
    val id: Int,
    val imageGalleryIds: List<Int>,
    val numOfComments: Int,
    val numOfDisLikes: Int,
    val numOfFavorites: Int,
    val numOfLikes: Int,
    val numOfShare: Int,
    val storyCollectionId: Int,
    val tags: List<String>,
    val timelineId: Int,
    val storyInfo: StoryInfoModel
)


data class Rate(
    val myRate: Int,
    val rateCount: Int,
    val rate_: Int
)

data class UserPostInfo(
    val disliked: Boolean,
    val favorite: Boolean,
    val liked: Boolean,
    val postId: Int
)