package ir.kidzyland.domain.models.auth

data class OTP(
    val keyId: String,
    val expiresIn: Int = 120,
)
