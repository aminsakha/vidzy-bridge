package ir.vidzy.domain.model

sealed class Product {
    abstract val postId: Long
    abstract val entityId: Long
    abstract val name: String
    abstract val description: String
    abstract val price: Int
    abstract val thumbnail: String?
}