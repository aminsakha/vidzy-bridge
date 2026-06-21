package ir.kidzyland.data.models.body

import java.util.UUID

data class OtpForParentBody(
    val deviceUid: String = UUID.randomUUID().toString(),
    val mobileNumber: String,
)
