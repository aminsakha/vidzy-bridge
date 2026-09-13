package ir.vidzy.data.model.response

import ir.vidzy.domain.model.PurchasedSubscription

data class ActiveSubscriptionItemDto(
    val plan: SubscriptionItemDto?,
    val status: String,
    val remained: Long,
    val usedSubscriptionPercentage: Int,
)

internal fun ActiveSubscriptionItemDto.toDomain(): PurchasedSubscription {
    return PurchasedSubscription(
        isConfirm = status == "SUBSCRIPTION_CONFIRM",
        remained = remained,
        name = plan?.name.orEmpty(),
    )
}
