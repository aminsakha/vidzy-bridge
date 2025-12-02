package ir.kidzyland.domain.models

data class SingleStory(
    val id: Long,
    val entityId: Long,
    val postId: Long?,
    val imagesGalleryModels: List<String>?,
    val imagesGalleryTimes: List<Int>?,
    val storyCollectionId: Long? = null,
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
    val persianName: String?,
    val previewImage: String?,
    val price: String?,
    val studio: String?,
    val summaryFile: String?,
    val text: String?,
    val isFaved: Boolean,
    val isRated: Boolean,
    val durationTime: String?,
    val size: Long? = 0,
    var downloadLink: String? = null,
    var downloadedBytes: Long = 0,
    var downloadState: DownloadState?,
    val category: String? = null,
    val episode: String? = null,
    val aboutStory: String? = null,
    val author: String? = null,
    val editor: String? = null,
    val translator: String? = null,
    val illustrator: String? = null,
    val soundDesigner: String? = null,
    val submitted: Boolean?,
    val rate: Float,
    val rateCount: Int
)

enum class DownloadState(val value: Int) {
    IS_DOWNLOADING(0),
    DOWNLOAD_COMPLETED(1),
    IS_PAUSED(2),
    HAS_ERROR(3)
}

//Int to Enum
inline fun <reified DownloadState : Enum<DownloadState>> Int.toDownloadState(): DownloadState? {
    return enumValues<DownloadState>().firstOrNull { it.ordinal == this }
}

//Enum to Int
inline fun <reified DownloadState : Enum<DownloadState>> DownloadState.toInt(): Int {
    return this.ordinal
}

typealias IsSearched = Boolean
typealias SearchedStoryState = Pair<IsSearched, SingleStory>
