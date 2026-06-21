package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.Voucher

data class VoucherItemDto(
    val active: Boolean,
    val hash: String,
    val name: String,
    val discountPercentage: Int,
    @SerializedName("allowedProducts")
    val ignoreSubscriptionPlans: MutableList<IgnoreSubscriptionPlanItemDto>,
)

internal fun VoucherItemDto.toDomain(): Voucher {
    return Voucher(
        active,
        hash,
        name,
        discountPercentage,
        ignoreSubscriptionPlans.map { item -> item.planProductId }.toMutableList(),
    )
}
