package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class SubscriptionItem(
    val id: Long,
    val productId: Long,
    val periodTypeCode: String,
    val periodCount: Int,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val cafeBazarProductId: String,
    val myketProductId: String,
    val imageHash: String?,
    val description: String
) {
    fun getPriceInToman(): Int = price / 10

    fun getBeforeDiscountPrice(priceInToman: Int): Int {
        return try {
            if (description.toInt() / 10 < priceInToman) priceInToman
            else description.toInt() / 10
        } catch (e: Exception) {
            priceInToman
        }
    }
}

data class ActiveSubscriptionItem(
    val plan: SubscriptionItem,
    val status: String,
    val remained: Long,
    val usedSubscriptionPercentage: Int
)

data class SubscriptionRequestItem(
    val plan: SubscriptionItem,
    val status: String?,
    val fromDate: Long,
    val toDate: Long,
    val invoiceId: Long?,
    val paymentGatewayURL: String?
)

data class UsageSubscriptionStatusItem(
    val isCandidForPurchase: Boolean,
    val isCandidForReserve: Boolean
)

data class VoucherItem(
    val active: Boolean,
    val hash: String,
    val name: String,
    val discountPercentage: Int,
    @SerializedName("allowedProducts")
    val ignoreSubscriptionPlans: MutableList<IgnoreSubscriptionPlanItem>
)

data class IgnoreSubscriptionPlanItem(
    val planProductId: Int,
    val planProductTitle: String
)

data class VoucherUsageItem(
    val voucherId: Long,
    val voucherHash: String,
    val voucherName: String,
    val voucherDiscountPercentage: Int
)