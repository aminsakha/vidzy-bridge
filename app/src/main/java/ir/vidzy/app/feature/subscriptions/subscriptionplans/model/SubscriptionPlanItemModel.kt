package ir.vidzy.app.feature.subscriptions.subscriptionplans.model

import ir.vidzy.app.BuildConfig
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration

data class SubscriptionPlanItemModel(
    val id: Long,
    val name: String,
    var price: Int,
    val afterDiscountPrice: Int = price,
    val cafeBazarProductId: String?,
    val myketProductId: String?,
    val productId: Long,
    val taxRate: Float,
    val isDiscountPrice: Boolean = false,
    val seconds: Long = 0,
    val periodType: SubscriptionDuration = SubscriptionDuration.DAILY,
    val periodCount: Int = 0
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
        isDiscountPrice = isDiscountPrice,
        seconds = seconds,
        periodType = periodType,
        periodCount = periodCount
    )

internal fun SubscriptionPlanItemModel.toSubscription(voucher: String): Subscription =
    Subscription(
        id = id,
        productId = productId,
        name = name,
        price = price,
        afterDiscountPrice = afterDiscountPrice,
        isDiscountPrice = isDiscountPrice,
        voucher = voucher,
        cafeBazarProductId = cafeBazarProductId,
        myketProductId = myketProductId,
        taxRate = taxRate,
        seconds = seconds,
        periodType = periodType,
        periodCount = periodCount
    )

internal fun SubscriptionPlanItemModel.toSubscriptionBill(): SubscriptionBillModel =
    SubscriptionBillModel(
        id = id,
        name = name,
        price = price,
        afterDiscountPrice = afterDiscountPrice,
        productId = productId,
        taxRate = taxRate,
        marketProductId = if (BuildConfig.FLAVOR == "bazaar") cafeBazarProductId else myketProductId
    )
