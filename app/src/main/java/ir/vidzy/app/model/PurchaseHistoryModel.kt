package ir.vidzy.app.model

data class PurchaseHistoryModel(
    val status: String,
    val name: String,
    val fromDate: Long,
    val toDate: Long,
    val priceBeforeCountToman: Long?,
    val priceAfterCountToman: Long?,
    val voucherHash: String?,
    val paymentDate: Long?,
    val paymentBillNumber: String?,
    val parentSsoId: Long,
    val isActive: Boolean?
) {


    fun isZypodCollaborationSubscription() = this.name.contains("زیپاد")
}