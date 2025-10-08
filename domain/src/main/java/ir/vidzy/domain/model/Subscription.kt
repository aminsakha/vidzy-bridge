package ir.vidzy.domain.model

data class Subscription(
    val id: Long,
    val productId: Long,
    val periodType: PeriodType,
    val periodCount: Int,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val seconds: Long,
    val cafeBazarProductId: String = "",
    val myketProductId: String = "",
    val imageHash: String?,
    val beforeDiscountPrice: Int
)

enum class PeriodType {
    DAILY, MONTHLY, YEARLY
}

data class Voucher(
    val active: Boolean,
    val hash: String,
    val name: String,
    val discountPercentage: Int,
    val ignoreSubscriptionPlans: MutableList<Int>
)

data class SubscriptionRequest(
    val plan: Subscription,
    val status: String?,
    val isActivated: Boolean,
    val invoiceId: Long?,
    val seconds: Long,
    val paymentURL: String?,
    val purchaseBazaarToken: String = ""
) {
    fun isConfirmed(): Boolean = status == "SUBSCRIPTION_CONFIRM"
}


data class UsageSubscriptionStatus(
    val isCandidForPurchase: Boolean,
    val isCandidForReserve: Boolean
)

data class PurchasedSubscription(
    val isConfirm: Boolean,
    val remained: Long,
    val name: String
)


data class PurchaseHistory(
    val id: Long,
    val plan: Purchase,
    val status: String,
    val fromDate: Long,
    val toDate: Long,
    val invoiceInfo: InvoiceInfo?,
    val parentSsoId: Long
)

data class Purchase(
    val id: Long,
    val productId: Long,
    val periodTypeCode: String,
    val periodCount: Int,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val cafeBazarProductId: String?,
    val myketProductId: String?,
    val imageHash: String?,
    val description: String?
)

data class InvoiceInfo(
    val invoiceId: Long,
    val paymentBillNumber: String,
    val paymentDate: Long,
    val totalAmount: Long,
    val payableAmount: Long,
    val totalAmountWithoutDiscount: Long,
    val payed: Boolean,
    val canceled: Boolean,
    val voucherHash: String?,
    val canceledDate: Long?
)