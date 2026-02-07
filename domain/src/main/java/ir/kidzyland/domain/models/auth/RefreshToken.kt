package ir.kidzyland.domain.models.auth

data class RefreshToken(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String,
)