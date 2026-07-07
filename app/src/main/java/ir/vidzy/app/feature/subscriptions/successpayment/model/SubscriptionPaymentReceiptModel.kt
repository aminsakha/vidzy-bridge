package ir.vidzy.app.feature.subscriptions.successpayment.model

data class SubscriptionPaymentReceiptModel(
    val trackingCode: String,
    val amountPaid: String,
    val productName: String
)
