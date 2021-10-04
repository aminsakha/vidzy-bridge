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
    @SerializedName("accessToken")
    var accessToken: String,
    @SerializedName("refreshToken")
    val refreshToken: String,
    @SerializedName("expiresIn")
    val expiresIn: Int,
)