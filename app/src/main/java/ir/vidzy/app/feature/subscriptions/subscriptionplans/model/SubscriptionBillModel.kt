package ir.vidzy.app.feature.subscriptions.subscriptionplans.model

import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration

data class SubscriptionBillModel(
    val id: Long,
    val productId: Long,
    val marketProductId: String?,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val afterDiscountPrice: Int
) {
    val taxPrice = (price * taxRate).toInt()
    val discountPrice = price - afterDiscountPrice
    val finalPrice = afterDiscountPrice + taxPrice
}

internal fun SubscriptionBillModel.toSubscription(voucher: String) = Subscription(
    id = id,
    productId = productId,
    name = name,
    price = price,
    taxRate = taxRate,
    afterDiscountPrice = afterDiscountPrice,
    cafeBazarProductId = marketProductId,
    myketProductId = marketProductId,
    periodCount = 0,
    periodType = SubscriptionDuration.DAILY,
    seconds = 0,
    imageHash = "",
    isDiscountPrice = price != afterDiscountPrice,
    voucher = voucher
)

internal fun SubscriptionBillModel.toDomain(voucher: String) = Subscription(
    id = id,
    productId = productId,
    name = name,
    price = price,
    taxRate = taxRate,
    afterDiscountPrice = afterDiscountPrice,
    cafeBazarProductId = marketProductId,
    myketProductId = marketProductId,
    periodCount = 0,
    periodType = SubscriptionDuration.DAILY,
    seconds = 0,
    imageHash = "",
    isDiscountPrice = price != afterDiscountPrice,
    voucher = voucher
)