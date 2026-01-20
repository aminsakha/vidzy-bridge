package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.SubscriptionDuration
import kotlinx.parcelize.Parcelize

@Parcelize
data class SubscriptionModel(
    val id: Long,
    val periodType: SubscriptionDuration,
    val periodCount: Int,
    val name: String,
    var price: Int,
    val taxRate: Float,
    val seconds: Long,
    val cafeBazarProductId: String?,
    val myketProductId: String?,
    val productId: Long,
    val imageHash: String?,
    var beforeDiscountPrice: Int,
    var discountPrice:Int=0,
    var voucher:String? =null
) : Parcelable {
    fun isFree(): Boolean = price == 0
}