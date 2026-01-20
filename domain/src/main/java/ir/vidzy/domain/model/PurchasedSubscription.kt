package ir.vidzy.domain.model

data class PurchasedSubscription(
    val isConfirm: Boolean,
    val remained: Long,
    val name: String
)
