package ir.kidzyland.data.models.response

import com.google.gson.annotations.SerializedName


data class StoryItem(
    val id: Int,
    val entityId: Int,
    val postId: Int?,
    val name: String,
    val description: String?,
    val numOfLikes: Int,
    val numOfDisLikes: Int,
    val numOfShare: Int,
    val numOfFavorites: Int,
    val numOfComments: Int,
    val tags: List<String>?,
    val tagTrees: List<TagTree>?,
    val rate: Rate,
    val userPostInfo: Any?,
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
    @SerializedName("7024:02-0004867:0") val previewImage2: CustomFieldItem?,
    @SerializedName("7023:02-0007830:0") val coverImage2: CustomFieldItem?,
    @SerializedName("7095:02-0007824:0") val interactive: CustomFieldItem?,
    @SerializedName("7091:02-0007853:0") val collectionName: CustomFieldItem?,
    @SerializedName("7106:02-0007842:0") val displayModeContent: CustomFieldItem?
)

data class TagTree(
    val id: Int,
    val name: String,
    val code: String,
    val level: Int?,
    val enable: Boolean?,
    val children: List<TagTree>?, // Recursive if nested trees
    val metadata: Any?,
    val siblingOrder: Any?
)

data class Rate(
    val rate: Double,
    val rateCount: Int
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
    @SerializedName("7024:02-0004867:0") val previewImage2: CustomFieldItem?,
    @SerializedName("7023:02-0007830:0") val coverImage2: CustomFieldItem?,
    @SerializedName("7095:02-0007824:0") val interactive: CustomFieldItem?,
    @SerializedName("7091:02-0007853:0") val collectionName: CustomFieldItem?,
    @SerializedName("7106:02-0007842:0") val displayModeContent: CustomFieldItem?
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