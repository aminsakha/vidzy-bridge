package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.ImageGalleryModel

data class StoryListResponse(
    val entities: List<StoryItem>
)

data class StoryItem(
    val entityId: Long,
    val fields: Fields,
    val id: Long,
    val imagesGalleryModels: List<ImageGalleryModel>,
    val tags: List<String>?,
    val timelineId: Long?,
    val userPostInfo: UserPostInfoItem?,
    val isFaved: Boolean,
    val isRated: Boolean,
    val submitted: Boolean?,
)

data class Fields(
    val audioFile: FieldValue?,
    val audioTitle: FieldValue?,
    val collectionPersianName: FieldValue?,
    val coverImage: FieldValue?,
    val displayMode: FieldValue?,
    val episode: FieldValue?,
    val englishName: FieldValue?,
    val narrators: FieldValue?,
    val aboutStory: FieldValue?,
    val author: FieldValue?,
    val editor: FieldValue?,
    val translator: FieldValue?,
    val illustrator: FieldValue?,
    val soundDesigner: FieldValue?,
    val persianName: FieldValue?,
    val previewImage: FieldValue?,
    val price: FieldValue?,
    val studio: FieldValue?,
    val summaryFile: FieldValue?,
    val text: FieldValue?,
    val durationTime: FieldValue?
)

data class UserPostInfoItem(
    val disliked: Boolean,
    val favorite: Boolean,
    val liked: Boolean,
    val postId: Long
)