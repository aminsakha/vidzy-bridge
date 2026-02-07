package ir.kidzyland.data.models.body

data class VerifyOtpForParentBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)
