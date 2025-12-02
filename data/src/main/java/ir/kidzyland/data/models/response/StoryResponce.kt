package ir.kidzyland.data.models.response

import com.google.gson.annotations.SerializedName


data class StoryItem(
    val id: Int?,
    val entityId: Long,
    val postId: Int?,
    val name: String,
    val description: String?,
    val numOfLikes: Int,
    val numOfDisLikes: Int,
    val numOfShare: Int?,
    val numOfFavorites: Int,
    val numOfComments: Int,
    val tags: List<String>?,
    val tagTrees: List<TagTree>?,
    val rate: Rate?,
    val userPostInfo: UserPostInfoItem?,
    val customFields: CustomFields?,
    val imageGalleryIds: List<String>,
    val imageGallery: List<ImageGalleryItemDto>?
)

data class ImageGalleryItemDto(
    val imageHash: String?,
    val displayTime: Int?,
    val order: Int?
)

data class TagTree(
    val id: Int,
    val name: String,
    val code: String,
    val level: Int?,
    val enable: Boolean?,
    val children: List<TagTree>?,
    val siblingOrder: Any?
)

data class Rate(
    val rate: Float,
    val rateCount: Int,
    val myRate: Int
)


data class CustomFieldItem(
    @SerializedName("fieldName") val name: String,
    @SerializedName("fieldValue") val value: String?
)

data class CustomFields(
    @SerializedName("price") val price: CustomFieldItem?,
    @SerializedName("availableCount") val availableCount: CustomFieldItem?,
    @SerializedName("previewImage") val previewImage: CustomFieldItem?,
    @SerializedName("persianName") val persianName: CustomFieldItem?,
    @SerializedName("englishName") val englishName: CustomFieldItem?,
    @SerializedName("characterName") val characterName: CustomFieldItem?,
    @SerializedName("childDescription") val childDescription: CustomFieldItem?,
    @SerializedName("parentsDescription") val parentsDescription: CustomFieldItem?,
    @SerializedName("coverImage") val coverImage: CustomFieldItem?,
    @SerializedName("ageRange") val ageRange: CustomFieldItem?,
    @SerializedName("summaryFile") val summaryFile: CustomFieldItem?,
    @SerializedName("durationTime") val durationTime: CustomFieldItem?,
    @SerializedName("narrators") val narrators: CustomFieldItem?,
    @SerializedName("studio") val studio: CustomFieldItem?,
    @SerializedName("displayMode") val displayMode: CustomFieldItem?,
    @SerializedName("audioTitle") val audioTitle: CustomFieldItem?,
    @SerializedName("audioFile") val audioFile: CustomFieldItem?,
    @SerializedName("freeDownloadLimitCount") val freeDownloadLimitCount: CustomFieldItem?,
    @SerializedName("aboutStory") val aboutStory: CustomFieldItem?,
    @SerializedName("author") val author: CustomFieldItem?,
    @SerializedName("translator") val translator: CustomFieldItem?,
    @SerializedName("illustrator") val illustrator: CustomFieldItem?,
    @SerializedName("editor") val editor: CustomFieldItem?,
    @SerializedName("soundDesigner") val soundDesigner: CustomFieldItem?,
)


data class UserPostInfoItem(
    val disliked: Boolean,
    val favorite: Boolean,
    val liked: Boolean,
    val postId: Long
)
