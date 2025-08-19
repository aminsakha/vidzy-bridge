package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName


data class RequestOTPResponse(
    val keyId: String
)

data class RefreshTokenResponse(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String?
)

data class ConfirmOtpForParentResponse(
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

data class CreateChildResponse(
    val accessToken: String,
    val age: Int,
    val avatar: String?,
    val expiresIn: Int,
    val gender: Int,
    val nickname: String,
    val refreshToken: String,
    val ssoId: String,
    val userId: Long,
    val username: String
)

