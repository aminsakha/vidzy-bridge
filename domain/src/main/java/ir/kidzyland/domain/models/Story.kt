package ir.kidzyland.domain.models

data class Story(
    val id: Int,
    val imageGalleryIds: List<Int>,
    val numOfComments: Int,
    val numOfDisLikes: Int,
    val numOfFavorites: Int,
    val numOfLikes: Int,
    val numOfShare: Int,
    val rate: Rate,
    val storyCollectionId: Int,
    val tags: List<String>,
    val timelineId: Int,
    val userPostInfo: UserPostInfo,
    val storyInfo: StoryInfo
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