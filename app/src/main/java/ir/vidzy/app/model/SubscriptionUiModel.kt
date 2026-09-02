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
    var voucher: String? = null
) : Parcelable {
    fun isFree(): Boolean = price == 0
}

fun Subscription.toPresentation(): SubscriptionUiModel = SubscriptionUiModel(
    id = id,
    periodType = periodType,
    periodCount = periodCount,
    name = name,
    price = price,
    taxRate = taxRate,
    seconds = seconds,
    cafeBazarProductId = cafeBazarProductId.orEmpty(),
    myketProductId = myketProductId.orEmpty(),
    productId = productId,
    imageHash = imageHash.orEmpty(),
    beforeDiscountPrice = 0,
    discountPrice = afterDiscountPrice,
    voucher = voucher
)

fun SubscriptionUiModel.toDomain(): Subscription = Subscription(
    id = id,
    productId = productId,
    periodType = periodType,
    periodCount = periodCount,
    name = name,
    price = price,
    taxRate = taxRate,
    seconds = seconds,
    cafeBazarProductId = cafeBazarProductId,
    myketProductId = myketProductId,
    imageHash = imageHash,
    afterDiscountPrice = discountPrice,
    isDiscountPrice = discountPrice > 0,
    voucher = voucher.orEmpty()
)
