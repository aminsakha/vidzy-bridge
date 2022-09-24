package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName


data class RequestOTPResponse(
    val keyId: String
)

data class ConfirmOTPResponse(
    val userId: Long,
    val username: String,
    val accessToken: String,
    val refreshToken: String,
)

data class RequestSSOTokenResponse(
    @SerializedName("accessToken")
    var accessToken: String,
    @SerializedName("refreshToken")
    val refreshToken: String,
    @SerializedName("expiresIn")
    val expiresIn: Int,
)


data class RefreshTokenResponse(
    var accessToken: String,
    val refreshToken: String,
)

data class ConfirmOtpForParentResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val idToken: String,
    val ssoId: String,
    val userId: Long,
    val username: String
)

data class ChildLoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val age: Int,
    val avatar: String,
    val nickname: String,
    val ssoId: String,
    val userId: Long,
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

