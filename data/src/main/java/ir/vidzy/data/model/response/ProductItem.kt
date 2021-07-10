package ir.vidzy.data.model.response


sealed class ProductItem {
    abstract val postId: Long
    abstract val entityId: Long
    abstract val name: String
    abstract val description: String
    abstract val price: Int
    abstract val thumbnailImageHash: String
}

