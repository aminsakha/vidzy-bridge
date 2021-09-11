package ir.vidzy.data.model.response

data class SubscriptionItem(
    val id: Long,
    val productId: Long,
    val periodTypeCode: String,
    val periodCount: Int,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val enable: Boolean
) {
    fun calculateTex(): Int = (price * taxRate).toInt()
}

data class ActiveSubscriptionItem(
    val plan: SubscriptionItem,
    val status: String,
    val remained: Long
)

data class SubscriptionRequestItem(
    val plan: SubscriptionItem,
    val status: String,
    val paymentGatewayURL: String
)