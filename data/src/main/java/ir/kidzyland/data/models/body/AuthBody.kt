package ir.kidzyland.data.models.body

import java.util.*

data class RequestOTPBodyForParent(
    val deviceUid: String = UUID.randomUUID().toString(),
    val mobileNumber: String
)

data class RequestOTPBody(
    val deviceUid: String = UUID.randomUUID().toString(),
    val mobileNumber: String,
    val childUserName: String? = ""
)

data class VerifyOtpForParentBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)

data class ConfirmOTPBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String,
    val deviceId: String
)

data class ChildLoginBody(
    val mobile: String,
    val keyId: String,
    val childSSOId: Long,
    val deviceId: String,
    val parentIdToken: String,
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