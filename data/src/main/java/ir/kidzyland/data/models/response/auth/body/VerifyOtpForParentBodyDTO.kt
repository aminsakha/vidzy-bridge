package ir.kidzyland.data.models.response.auth.body

data class VerifyOtpForParentBodyDTO(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)
