package ir.kidzyland.domain.models

data class OTPResponse(
    val keyId: String,
    val expiresIn: Int = 120,
)
