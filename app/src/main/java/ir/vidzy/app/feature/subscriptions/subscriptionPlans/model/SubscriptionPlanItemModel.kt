package ir.vidzy.app.feature.subscriptions.subscriptionPlans.model

import ir.vidzy.domain.model.Subscription

data class SubscriptionPlanItemModel(
    val id: Long,
    val name: String,
    var price: Int,
    val afterDiscountPrice: Int,
    val cafeBazarProductId: String?,
    val myketProductId: String?,
    val productId: Long,
    val isDiscountPrice: Boolean = false
)

internal fun Subscription.toSubscriptionPlanItemModel(): SubscriptionPlanItemModel =
    SubscriptionPlanItemModel(
        id = id,
        name = name,
        price = price,
        cafeBazarProductId = cafeBazarProductId,
        myketProductId = myketProductId,
        productId = productId,
        afterDiscountPrice = afterDiscountPrice,
        isDiscountPrice = isDiscountPrice
    )

internal fun SubscriptionPlanItemModel.toSubscription(voucher: String): Subscription =
    Subscription(
        id = id,
        name = name,
        price = price,
        cafeBazarProductId = cafeBazarProductId,
        myketProductId = myketProductId,
        productId = productId,
        afterDiscountPrice = afterDiscountPrice,
        isDiscountPrice = isDiscountPrice,
        voucher = voucher,
    )
