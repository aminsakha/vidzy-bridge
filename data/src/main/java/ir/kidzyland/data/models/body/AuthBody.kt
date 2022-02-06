package ir.kidzyland.data.models.body

import com.squareup.moshi.Json
import java.util.*

data class RequestOTPBody(
    @Json(name = "DeviceUid")
    val uid: String = UUID.randomUUID().toString(),
    @Json(name = "MobileNumber")
    val mobileNumber: String,
    val childUserName: String? = ""
)

data class ConfirmOTPBody(
    @Json(name = "Code")
    val code: String,
    @Json(name = "KeyId")
    val keyId: String,
    @Json(name = "MobileNumber")
    val mobileNumber: String,
    @Json(name = "DeviceId")
    val deviceId: String
)

data class RequestSSOTokenBody(
    val code: String
)

data class RefreshTokenBody(
    val refreshToken: String
)

data class RevokeTokenBody(
    val refreshToken: String
)