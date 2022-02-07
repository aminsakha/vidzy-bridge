package ir.kidzyland.data.models.response

data class StoryListResponse(
    val entities: List<StoryItem>?,
    val totalCount: Int,
    val page: Int
)

data class StoryItem(
    val entityId: Int,
    val fields: StoryInfoItem,
    val id: Int,
    val imagesGallery: List<String>?,
    val numOfComments: Int?,
    val numOfDisLikes: Int?,
    val numOfFavorites: Int?,
    val numOfLikes: Int?,
    val numOfShare: Int?,
    val rate: RateItem?,
    val storyCollectionId: Int?,
    val tags: List<String>?,
    val timelineId: Int,
    val userPostInfo: UserPostInfoItem?
)

data class StoryInfoItem(
    val ageRange: FieldValue?,
    val audioFile: FieldValue?,
    val audioTitle : FieldValue?,
    val availableCount: FieldValue?,
    val characterName: FieldValue?,
    val childDescription: FieldValue?,
    val collectionPersianName: FieldValue?,
    val coverImage: FieldValue?,
    val displayMode: FieldValue?,
    val durationTime: FieldValue?,
    val englishName: FieldValue?,
    val narrators: FieldValue?,
    val studio: FieldValue?,
    val parentsDescription: FieldValue?,
    val persianName: FieldValue?,
    val previewImage: FieldValue?,
    val price: FieldValue?,
    val summaryFile: FieldValue?,
    val text: FieldValue?
)

data class RateItem(
    val myRate: Int,
    val rateCount: Int,
    val rate_: Int
)

data class UserPostInfoItem(
    val disliked: Boolean,
    val favorite: Boolean,
    val liked: Boolean,
    val postId: Int
)