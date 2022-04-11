package ir.kidzyland.data.models.response


data class RequestOTPResponse(
    val keyId: String
)

data class ConfirmOTPResponse(
    val userId: Long,
    val username: String,
    val accessToken: String,
    val refreshToken: String,
) {
    val age: Int = 0
}

data class RequestSSOTokenResponse(
    var accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
)


data class RefreshTokenResponse(
    var accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
)