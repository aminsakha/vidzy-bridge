package ir.vidzy.data.model.response

import ir.vidzy.domain.model.SubscriptionRequest

data class SubscriptionRequestItemDto(
    val plan: SubscriptionItemDto,
    val status: String?,
    val fromDate: Long,
    val toDate: Long,
    val invoiceId: Long?,
    val paymentGatewayURL: String?,
)

internal fun SubscriptionRequestItemDto.toDomain(): SubscriptionRequest {
    val isActivated = status == "SUBSCRIPTION_CONFIRM" || plan.price == 0
    val seconds = (toDate - fromDate) / 1000
    return SubscriptionRequest(
        plan = plan.toDomain(),
        status = status,
        isActivated = isActivated,
        invoiceId = invoiceId,
        seconds = seconds,
        paymentURL = paymentGatewayURL,
    )
}
