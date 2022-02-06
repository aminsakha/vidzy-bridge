package ir.kidzyland.data.models.response

import com.squareup.moshi.Json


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
    @Json(name = "accessToken")
    var accessToken: String,
    @Json(name = "refreshToken")
    val refreshToken: String,
    @Json(name = "expiresIn")
    val expiresIn: Int,
)


data class RefreshTokenResponse(
    @Json(name = "accessToken")
    var accessToken: String,
    @Json(name = "refreshToken")
    val refreshToken: String,
    @Json(name = "expiresIn")
    val expiresIn: Int,
)