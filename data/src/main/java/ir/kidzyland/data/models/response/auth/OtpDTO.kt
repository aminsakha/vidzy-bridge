package ir.kidzyland.data.models.response.auth

import ir.kidzyland.domain.models.auth.OTP

data class OtpDTO(
    val keyId: String,
    val expires_in: Int?
)

fun OtpDTO.toDomain() = OTP(
    keyId = keyId,
    expiresIn = expires_in ?: 120
)
