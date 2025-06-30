package ir.kidzyland.data.models.response


data class RequestOTPResponse(
    val keyId: String,
    val expires_in: Int?
)

data class VerifyOtpForParentResponse(
    val accessToken: String,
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
    val age: Int?,
    val avatar: String?,
    val nickname: String?,
    val ssoId: String,
    val userId: Long,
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


data class CreateChildResponse(
    val accessToken: String,
    val age: Int?,
    val avatar: String?,
    val expiresIn: Int,
    val gender: Int?,
    val nickname: String?,
    val refreshToken: String,
    val ssoId: String,
    val userId: Int,
    val username: String
)

data class RefreshTokenItem(
    var singleResult: RefreshTokenResponse,
)

data class RefreshTokenResponse(
    var accessToken: String,
    val refreshToken: String,
)