package ir.vidzy.tv.common.model

import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration

data class SubscriptionModel(
    val id: Long,
    val periodType: SubscriptionDuration,
    val periodCount: Int,
    val name: String,
    var price: Int,
    val taxRate: Float,
    val seconds: Long,
    val cafeBazarProductId: String,
    val myketProductId: String,
    val productId: Long,
    val imageHash: String?,
    var afterDiscountPrice: Int,
    var isDiscountPrice: Boolean = false,
    var discountPrice: Int = 0,
    var voucher: String? = null,
) {
    fun isFree(): Boolean = price == 0

    fun formatBalanceBeforeDiscount() = "$price تومان"

    fun formatBalanceAfterDiscount() = "$discountPrice تومان"
}

fun SubscriptionModel.toDomain(): Subscription {
    return Subscription(
        id,
        productId,
        periodType,
        periodCount,
        name,
        price,
        taxRate,
        seconds,
        cafeBazarProductId,
        myketProductId,
        imageHash,
        afterDiscountPrice,
        isDiscountPrice,
        voucher ?: ""
    )
}
