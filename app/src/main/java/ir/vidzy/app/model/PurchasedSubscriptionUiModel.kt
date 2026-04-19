package ir.vidzy.app.model

import ir.vidzy.domain.model.PurchasedSubscription

data class PurchasedSubscriptionUiModel(
    val isConfirm: Boolean,
    val endTime: Long,
    val name: String,
) {
    fun hasSubscription() = endTime > 0 && isConfirm
}

fun PurchasedSubscription.toPresentation(): PurchasedSubscriptionUiModel {
    return PurchasedSubscriptionUiModel(isConfirm, remained, name)
}
