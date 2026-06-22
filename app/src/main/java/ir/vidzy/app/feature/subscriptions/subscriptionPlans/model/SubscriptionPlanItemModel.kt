package ir.vidzy.app.feature.subscriptions.subscriptionPlans.model

import ir.vidzy.domain.model.Subscription

data class SubscriptionPlanItemModel(
    val id: Long,
    val name: String,
    var price: Int,
    val beforeDiscountPrice: Int,
    val cafeBazarProductId: String?,
    val myketProductId: String?,
    val productId: Long,
    val isDiscountPrice: Boolean = false
)

internal fun Subscription.toSubscriptionPlanItemModel(isDiscountPrice: Boolean): SubscriptionPlanItemModel =
    SubscriptionPlanItemModel(
        id = id,
        name = name,
        price = price,
        cafeBazarProductId = cafeBazarProductId,
        myketProductId = myketProductId,
        productId = productId,
        beforeDiscountPrice = beforeDiscountPrice,
        isDiscountPrice = isDiscountPrice
    )
