package ir.kidzyland.domain.models.story

data class Story(
    val id: Long,
    val entityId: Long = id,
    val postId: Long? = null,
    val imagesGalleryModels: List<String>? = null,
    val imagesGalleryTimes: List<Int>? = null,
    val storyCollectionId: Long? = null,
    val tags: List<String>? = null,
    val timelineId: Long? = null,
    val hasSubscription: Boolean = false,
    val audioFile: String? = null,
    val audioTitle: String? = null,
    val collectionPersianName: String? = null,
    val coverImage: String? = null,
    val displayMode: String? = null,
    val englishName: String? = null,
    val narrators: String? = null,
    val persianName: String? = null,
    val previewImage: String? = null,
    val price: String? = null,
    val studio: String? = null,
    val summaryFile: String? = null,
    val text: String? = null,
    val isFaved: Boolean = false,
    val isRated: Boolean = false,
    val durationTime: String? = null,
    val size: Long? = 0,
    var downloadLink: String? = null,
    var downloadedBytes: Long = 0,
    var downloadState: DownloadState? = null,
    val category: String? = null,
    val episode: String? = null,
    val aboutStory: String? = null,
    val author: String? = null,
    val editor: String? = null,
    val translator: String? = null,
    val illustrator: String? = null,
    val soundDesigner: String? = null,
    val submitted: Boolean? = null,
    val rate: Float = 0f,
    val rateCount: Int = 0,
) {
    val title: String
        get() = persianName?.takeIf(String::isNotBlank)
            ?: englishName?.takeIf(String::isNotBlank)
            ?: audioTitle?.takeIf(String::isNotBlank)
            ?: ""

    val imageUrl: String?
        get() = previewImage?.takeIf(String::isNotBlank)
            ?: coverImage?.takeIf(String::isNotBlank)
}

enum class DownloadState(val value: Int) {
    IS_DOWNLOADING(0),
    DOWNLOAD_COMPLETED(1),
    IS_PAUSED(2),
    HAS_ERROR(3),
}

// Int to Enum
inline fun <reified DownloadState : Enum<DownloadState>> Int.toDownloadState(): DownloadState? {
    return enumValues<DownloadState>().firstOrNull { it.ordinal == this }
}

// Enum to Int
inline fun <reified DownloadState : Enum<DownloadState>> DownloadState.toInt(): Int {
    return this.ordinal
}
