package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration
import kotlinx.parcelize.Parcelize

@Parcelize
data class SubscriptionUiModel(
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
    var discountPrice: Int = 0,
    var voucher: String? = null,
) : Parcelable {
    fun isFree(): Boolean = price == 0
}

fun Subscription.toPresentation(): SubscriptionUiModel {
    return SubscriptionUiModel(
        id,
        periodType,
        periodCount,
        name,
        price,
        taxRate,
        seconds,
        cafeBazarProductId ?: "",
        myketProductId ?: "",
        productId,
        imageHash,
        beforeDiscountPrice,
    )
}

fun SubscriptionUiModel.toDomain(): Subscription {
    return Subscription(
        id,
        productId,
        periodType,
        periodCount,
        name,
        price,
        taxRate,
        seconds,
        cafeBazarProductId,
        myketProductId,
        imageHash,
        beforeDiscountPrice,
    )
}
