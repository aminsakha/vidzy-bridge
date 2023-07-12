package ir.vidzy.app.model

import ir.vidzy.domain.model.PeriodType

data class SubscriptionModel(
    val id: Long,
    val periodType: PeriodType,
    val periodCount: Int,
    val name: String,
    val price: Int,
    val taxRate: Float,
    val seconds: Long,
    val cafeBazarProductId: String,
    val myketProductId: String,
    val productId: Long,
    val imageHash: String?,
    val beforeDiscountPrice: Int
) {
    fun isFree(): Boolean = price == 0
}