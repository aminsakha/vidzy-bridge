package ir.vidzy.app.feature.subscriptions.subscriptionplans.model

import ir.vidzy.app.BuildConfig
import ir.vidzy.domain.model.Subscription

data class SubscriptionPlanItemModel(
    val id: Long,
    val name: String,
    var price: Int,
    val afterDiscountPrice: Int = price,
    val cafeBazarProductId: String?,
    val myketProductId: String?,
    val productId: Long,
    val taxRate: Float,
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
        taxRate = taxRate,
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

internal fun SubscriptionPlanItemModel.toSubscriptionBill(): SubscriptionBillModel =
    SubscriptionBillModel(
        id = id,
        name = name,
        price = price,
        afterDiscountPrice = price,
        productId = productId,
        taxRate = taxRate,
        marketProductId = (if (BuildConfig.FLAVOR == "bazaar") cafeBazarProductId else myketProductId)
            ?: ""
    )
