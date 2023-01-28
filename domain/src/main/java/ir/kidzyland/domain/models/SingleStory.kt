package ir.kidzyland.domain.models

data class SingleStory(
    override val id: Long,
    override val entityId: Long,
    override val postId: Long?,
    override val imagesGallery: List<String>?,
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
    val durationTime : String?,
    val category : String? = null
) : Product()