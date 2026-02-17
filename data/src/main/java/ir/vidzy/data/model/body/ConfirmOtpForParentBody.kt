package ir.vidzy.data.model.body

data class ConfirmOtpForParentBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)
