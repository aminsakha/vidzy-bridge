package ir.vidzy.data.model.response

import ir.vidzy.domain.model.UsageSubscriptionStatus

data class UsageSubscriptionStatusItemDto(
    val isCandidForPurchase: Boolean,
    val isCandidForReserve: Boolean
)

internal fun UsageSubscriptionStatusItemDto.toDomain(isEndDialogShowedBefore: Boolean): UsageSubscriptionStatus {
    return UsageSubscriptionStatus(
        isCandidForPurchase && !isEndDialogShowedBefore,
        isCandidForReserve
    )
}
