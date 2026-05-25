package ir.kidzyland.data.models.response.story

import com.google.gson.annotations.SerializedName

data class CustomFieldsDTO(
    @SerializedName("price") val price: CustomFieldItemDTO?,
    @SerializedName("availableCount") val availableCount: CustomFieldItemDTO?,
    @SerializedName("previewImage") val previewImage: CustomFieldItemDTO?,
    @SerializedName("persianName") val persianName: CustomFieldItemDTO?,
    @SerializedName("englishName") val englishName: CustomFieldItemDTO?,
    @SerializedName("characterName") val characterName: CustomFieldItemDTO?,
    @SerializedName("childDescription") val childDescription: CustomFieldItemDTO?,
    @SerializedName("parentsDescription") val parentsDescription: CustomFieldItemDTO?,
    @SerializedName("coverImage") val coverImage: CustomFieldItemDTO?,
    @SerializedName("ageRange") val ageRange: CustomFieldItemDTO?,
    @SerializedName("summaryFile") val summaryFile: CustomFieldItemDTO?,
    @SerializedName("durationTime") val durationTime: CustomFieldItemDTO?,
    @SerializedName("narrators") val narrators: CustomFieldItemDTO?,
    @SerializedName("studio") val studio: CustomFieldItemDTO?,
    @SerializedName("displayMode") val displayMode: CustomFieldItemDTO?,
    @SerializedName("text") val text: CustomFieldItemDTO?,
    @SerializedName("audioTitle") val audioTitle: CustomFieldItemDTO?,
    @SerializedName("audioFile") val audioFile: CustomFieldItemDTO?,
    @SerializedName("text") val text: CustomFieldItemDTO?,
    @SerializedName("aboutStory") val aboutStory: CustomFieldItemDTO?,
    @SerializedName("author") val author: CustomFieldItemDTO?,
    @SerializedName("translator") val translator: CustomFieldItemDTO?,
    @SerializedName("illustrator") val illustrator: CustomFieldItemDTO?,
    @SerializedName("editor") val editor: CustomFieldItemDTO?,
    @SerializedName("soundDesigner") val soundDesigner: CustomFieldItemDTO?,
)
