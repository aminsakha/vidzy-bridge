package ir.vidzy.app.model

data class PurchasedSubscriptionModel(
    val isConfirm: Boolean,
    val endTime: Long,
    val name: String
) {
    fun hasSubscription() = endTime > 0 && isConfirm

    fun isZypodGift() = name.contains("زیپاد")

}
