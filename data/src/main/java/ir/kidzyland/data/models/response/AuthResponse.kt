package ir.kidzyland.data.models.response


data class RequestOTPResponse(
    val keyId: String,
    val expires_in: Int?
)

data class VerifyOtpForParentResponse(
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

data class ChildLoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val age: Int,
    val gender: Int,
    val image: String,
    val name: String,
    val ssoId: String,
    val userId: String,
    val username: String
)

data class ConfirmOTPResponse(
    val userId: Long,
    val username: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
) {
    val age: Int = 0
}

data class RefreshTokenItem(
    var singleResult: RefreshTokenResponse,
)

data class RefreshTokenResponse(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String,
)