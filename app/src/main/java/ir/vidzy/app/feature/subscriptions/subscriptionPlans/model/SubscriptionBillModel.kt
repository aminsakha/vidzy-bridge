package ir.vidzy.app.feature.subscriptions.subscriptionPlans.model

data class SubscriptionBillModel(
    val id: Long,
    val productId: Long,
    val marketProductId: String,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val afterDiscountPrice: Int
) {
    val taxPrice = (price * taxRate).toInt()
    val discountPrice = price - afterDiscountPrice
    val finalPrice = afterDiscountPrice + taxPrice
}
