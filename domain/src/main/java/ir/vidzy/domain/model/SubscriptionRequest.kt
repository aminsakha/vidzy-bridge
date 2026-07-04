package ir.vidzy.domain.model

data class SubscriptionRequest(
    val plan: Subscription,
    val status: String?,
    val isActivated: Boolean,
    val invoiceId: Long?,
    val seconds: Long,
    val paymentURL: String?,
    val purchaseBazaarToken: String = "",
)
