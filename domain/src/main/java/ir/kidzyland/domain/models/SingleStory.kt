package ir.kidzyland.domain.models

data class SingleStory(
    override val id: Long,
    override val entityId: Long,
    override val postId: Long?,
    override val imagesGalleryModels: List<String>?,
    override val storyCollectionId: Long? = null,
    override val tags: List<String>?,
    override val timelineId: Long?,
    override val hasSubscription: Boolean,
    override val audioFile: String?,
    override val audioTitle: String?,
    override val collectionPersianName: String?,
    override val coverImage: String?,
    override val displayMode: String?,
    override val englishName: String?,
    override val narrators: String?,
    override val persianName: String?,
    override val previewImage: String?,
    override val price: String?,
    override val studio: String?,
    override val summaryFile: String?,
    override val text: String?,
    override val type: ProductType = ProductType.SingleStory,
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
) : Product()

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