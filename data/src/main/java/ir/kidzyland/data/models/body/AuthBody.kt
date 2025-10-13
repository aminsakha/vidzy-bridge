package ir.kidzyland.data.models.body

import java.util.*

data class RequestOTPBodyForParent(
    val deviceUid: String = UUID.randomUUID().toString(),
    val mobileNumber: String
)

data class VerifyOtpForParentBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)

data class ChildLoginBody(
    val mobile: String,
    val keyId: String,
    val childSSOId: Long,
    val deviceId: String,
    val parentIdToken: String,
    )
