package ir.kidzyland.story.model

import android.os.Parcelable
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.ProductType
import kotlinx.android.parcel.Parcelize

@Parcelize
data class StoryModel(
    val id: Long,
    val entityId: Long,
    val postId: Long?,
    val imagesGallery: List<String>?,
    val imagesGalleryTimes: List<String>?,
    val storyCollectionId: Long?,
    val tags: List<String>?,
    val timelineId: Long?,
    val hasSubscription: Boolean,
    val audioFile: String?,
    val audioTitle: String?,
    val collectionPersianName: String?,
    val coverImage: String?,
    val displayMode: String?,
    val englishName: String?,
    val narrators: String?,
    val aboutStory: String?,
    val author: String?,
    val editor: String?,
    val translator: String?,
    val illustrator: String?,
    val soundDesigner: String?,
    val persianName: String?,
    val previewImage: String?,
    val price: String?,
    val studio: String?,
    val summaryFile: String?,
    val text: String?,
    val type: ProductType = ProductType.SingleStory,
    var isFaved: Boolean = false,
    val durationTime: String?,
    val category: String?,
    val episode: String?,
    var size: Long? = 0,
    var downloadLink: String? = null,
    var downloadedBytes: Long = 0,
    var downloadState: DownloadState?,
    var nightMode: Boolean = false,
    var isRated: Boolean = false,
    var submitted: Boolean? = false,
    var isDoneInCampaign: Boolean = false,
    val rate: Float,
    val rateCount: Int
) : Parcelable {

    fun isStoryDownloaded(): Boolean = downloadState == DownloadState.DOWNLOAD_COMPLETED

    fun isSubmitted() = submitted?:false
}

data class UserPostInfo(
    val disliked: Boolean,
    val favorite: Boolean,
    val liked: Boolean,
    val postId: Int
)