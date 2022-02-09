package ir.kidzyland.data.models.body

import com.squareup.moshi.Json
import java.util.*

data class RequestOTPBody(
    @field:Json(name = "deviceUid")
    val uid: String = UUID.randomUUID().toString(),
    val mobileNumber: String,
    val childUserName: String? = ""
)

data class ConfirmOTPBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String,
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