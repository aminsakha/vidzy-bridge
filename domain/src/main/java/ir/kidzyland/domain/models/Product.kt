package ir.kidzyland.domain.models

sealed class Product {
    abstract val type : ProductType
    abstract val id: Long
    abstract val entityId: Long
    abstract val postId : Long?
    abstract val imagesGallery: List<String>?
    abstract val imagesGalleryModels: List<ImageGalleryModel>?
    abstract val storyCollectionId: Long?
    abstract val tags: List<String>?
    abstract val timelineId: Long?
    abstract val hasSubscription: Boolean
    abstract val audioFile: String?
    abstract val audioTitle: String?
    abstract val collectionPersianName: String?
    abstract val coverImage: String?
    abstract val displayMode: String?
    abstract val englishName: String?
    abstract val narrators: String?
    abstract val persianName: String?
    abstract val previewImage: String?
    abstract val price: String?
    abstract val studio: String?
    abstract val summaryFile: String?
    abstract val text: String?
}


enum class ProductType {
    SingleStory, Collection, Episode
}

data class ImageGalleryModel(
    val hash: String,
    val displayTime: String
)