package ir.kidzyland.story.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class StoryInfoModel(
    val ageRange: String?,
    val audioFile: String?,
    val audioTitle : String?,
    val availableCount: String?,
    val characterName: String?,
    val childDescription: String?,
    val collectionPersianName: String?,
    val coverImage: String?,
    val displayMode: String?,
    val englishName: String?,
    val narrators: String?,
    val parentsDescription: String?,
    val persianName: String?,
    val previewImage: String?,
    val price: String?,
    val studio: String?,
    val summaryFile: String?,
    val text: String?
): Parcelable
