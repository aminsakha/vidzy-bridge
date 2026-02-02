package ir.kidzyland.data.models.response.auth.body

data class VerifyOtpForParentBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)
