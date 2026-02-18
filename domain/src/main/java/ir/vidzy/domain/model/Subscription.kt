package ir.vidzy.domain.model

data class Subscription(
    val id: Long,
    val productId: Long,
    val periodType: SubscriptionDuration,
    val periodCount: Int,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val seconds: Long,
    val cafeBazarProductId: String? = "",
    val myketProductId: String? = "",
    val imageHash: String?,
    val beforeDiscountPrice: Int
)

