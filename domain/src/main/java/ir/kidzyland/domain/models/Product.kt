package ir.kidzyland.domain.models

sealed class Product {
    abstract val fields: StoryInfo
    abstract val id: Int
    abstract val imageGalleryIds: List<Int>
    abstract val numOfComments: Int
    abstract val numOfDisLikes: Int
    abstract val numOfFavorites: Int
    abstract val numOfLikes: Int
    abstract val numOfShare: Int
    abstract val rate: Rate
    abstract val storyCollectionId: Int
    abstract val tags: List<String>
    abstract val timelineId: Int
    abstract val userPostInfo: UserPostInfo
    abstract val hasSubscription: Boolean
    abstract val thumbnail: String?
}


enum class ProductType {
    SingleStory, Serial, Season, Episode
}