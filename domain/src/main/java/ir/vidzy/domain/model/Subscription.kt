package ir.vidzy.domain.model

data class Subscription(
    var id: Long,
    var productId: Long,
    var periodType: SubscriptionDuration = SubscriptionDuration.DAILY,
    var periodCount: Int = 0,
    var name: String,
    var price: Int,
    var taxRate: Float = 0f,
    var seconds: Long = 0,
    var cafeBazarProductId: String? = "",
    var myketProductId: String? = "",
    var imageHash: String? = "",
    var afterDiscountPrice: Int,
    var isDiscountPrice: Boolean = false,
    var voucher: String
)

