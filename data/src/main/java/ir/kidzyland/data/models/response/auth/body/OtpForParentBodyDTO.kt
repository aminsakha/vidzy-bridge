package ir.kidzyland.data.models.response.auth.body

import java.util.UUID

data class OtpForParentBodyDTO(
    val deviceUid: String = UUID.randomUUID().toString(),
    val mobileNumber: String
)
