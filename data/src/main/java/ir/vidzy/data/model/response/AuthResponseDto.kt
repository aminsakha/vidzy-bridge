package ir.vidzy.data.model.response


data class RequestOTPResponseDto(
    val keyId: String,
    val expires_in: Int
)

data class RefreshTokenResponseDto(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String
)

data class ConfirmOtpForParentResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val idToken: String,
    val ssoId: String,
    val userId: Long,
    val username: String,
    val firstname: String,
    val lastname: String,
    val picture: String,
)

data class ChildLoginResponseDto(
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

