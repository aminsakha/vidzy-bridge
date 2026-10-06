package ir.vidzy.data.model.response

import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration

data class SubscriptionItemDto(
    val id: Long?,
    val productId: Long?,
    val periodTypeCode: String?,
    val periodCount: Int?,
    val name: String?,
    val price: Int?,
    val taxRate: Float?,
    val cafeBazarProductId: String? = null,
    val myketProductId: String? = null,
    val imageHash: String?,
    val description: String?,
) {
    fun getPriceInToman(): Int = (price ?: 0) / 10

    fun getBeforeDiscountPrice(priceInToman: Int): Int {
        description?.let {
            return try {
                if (description.toInt() / 10 < priceInToman) priceInToman
                else description.toInt() / 10
            } catch (e: Exception) {
                priceInToman
            }
        }
            ?: run {
                return priceInToman
            }
    }
}

internal fun SubscriptionItemDto.toDomain(): Subscription {
    val safePeriodTypeCode = periodTypeCode.orEmpty()
    val safePeriodCount = periodCount ?: 0

    val periodType: SubscriptionDuration =
        when (safePeriodTypeCode) {
            "SUBSCRIPTION_PLAN_PERIOD_TYPE_DAILY" -> SubscriptionDuration.DAILY
            "SUBSCRIPTION_PLAN_PERIOD_TYPE_YEARLY" -> SubscriptionDuration.YEARLY
            else -> SubscriptionDuration.MONTHLY
        }

    val seconds: Long =
        safePeriodCount.toLong() *
                when (periodType) {
                    SubscriptionDuration.DAILY -> 24 * 3600
                    SubscriptionDuration.MONTHLY -> 30 * 24 * 3600
                    SubscriptionDuration.YEARLY -> 365 * 24 * 3600
                }

    return Subscription(
        id = id ?: 0,
        productId = productId ?: 0,
        periodType = periodType,
        safePeriodCount, name.orEmpty(), getPriceInToman(), taxRate ?: 0f, seconds - 1,
        cafeBazarProductId.orEmpty(),
        myketProductId.orEmpty(),
        imageHash,
        getBeforeDiscountPrice(getPriceInToman()),
        false,
        ""
    )
}
