package ir.vidzy.domain.model

data class Serial(
    val postId: Long,
    val entityId: Long,
    val type: ProductType = ProductType.Serial,
    val name: String,
    val description: String?,
    val price: Int,
    val thumbnail: String?,
    val ageRange:Int
)