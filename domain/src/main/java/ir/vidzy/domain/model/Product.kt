package ir.vidzy.domain.model

sealed class Product :java.io.Serializable {
    abstract val postId: Long
    abstract val entityId: Long
    abstract val type: ProductType?
    abstract val name: String
    abstract val description: String?
    abstract val price: Int
    abstract val hasSubscription: Boolean
    abstract val thumbnail: String?
}

enum class ProductType {
    Serial, Season, Episode, Film , Banner,Character
}