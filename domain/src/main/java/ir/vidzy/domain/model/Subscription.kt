package ir.vidzy.domain.model

data class Subscription(
    val id: Long,
    val productId: Long,
    val periodType: PeriodType,
    val periodCount: Int,
    val name: String,
    val price: Int,
    val tax: Int,
    val enable: Boolean,
    val seconds: Long
)

enum class PeriodType {
    DAILY, MONTHLY, YEARLY
}

data class SubscriptionRequest(
    val plan: Subscription,
    val status: String,
    val paymentURL: String?
) {
    fun isConfirmed() : Boolean = status == "SUBSCRIPTION_CONFIRM"
}