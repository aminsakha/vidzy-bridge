package ir.vidzy.data.model.response


sealed class ProductItemDto {
    abstract val postId: Long
    abstract val entityId: Long
    abstract val cmsProductTypeUniqueId: String
    abstract val name: String
    abstract val description: String?
    abstract val price: Int
    abstract val imageHash: String?
}
