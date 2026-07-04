package ir.vidzy.domain.model

data class Voucher(
    val active: Boolean,
    val hash: String,
    val name: String,
    val discountPercentage: Int,
    val ignoreSubscriptionPlans: MutableList<Int>,
)
