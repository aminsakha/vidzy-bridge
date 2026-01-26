package ir.kidzyland.domain.models

data class RefreshToken(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String,
)
