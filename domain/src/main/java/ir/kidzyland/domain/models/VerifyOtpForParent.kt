package ir.kidzyland.domain.models

data class VerifyOtpForParent constructor(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val firstname: String,
    val idToken: String,
    val lastname: String,
    val picture: String,
    val ssoId: String,
    val userId: Long,
    val username: String
)
