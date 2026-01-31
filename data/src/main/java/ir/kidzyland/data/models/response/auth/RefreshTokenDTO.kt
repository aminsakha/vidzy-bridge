package ir.kidzyland.data.models.response.auth

import ir.kidzyland.domain.models.auth.RefreshToken

data class RefreshTokenDTO(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String,
)

fun RefreshTokenDTO.toDomain() = RefreshToken(
    accessToken = accessToken,
    refreshToken = refreshToken,
    idToken = idToken
)