package ir.kidzyland.data.models.body

import com.google.gson.annotations.SerializedName
import java.util.*

data class RequestOTPBody(
    val deviceUid: String = UUID.randomUUID().toString(),
    val mobileNumber: String
)

data class VerifyOtpForParentBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)

data class ChildLoginBody(
    val idToken: String,
    val keyId: String,
    val childSsoId : Long,
    val deviceId: String,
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