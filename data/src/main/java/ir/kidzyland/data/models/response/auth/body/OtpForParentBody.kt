package ir.kidzyland.data.models.response.auth.body

import java.util.UUID

data class OtpForParentBody(
    val deviceUid: String = UUID.randomUUID().toString(),
    val mobileNumber: String
)
