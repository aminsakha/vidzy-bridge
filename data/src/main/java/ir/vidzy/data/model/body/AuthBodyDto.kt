package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName
import java.util.*


data class RequestOtpParentBodyDto(
    @SerializedName("deviceUid")
    val uid: String = UUID.randomUUID().toString(),
    @SerializedName("mobileNumber")
    val mobileNumber: String
)

data class ConfirmOtpForParentBodyDto(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)

data class ChildLoginBodyDto(
    val mobile: String,
    val parentIdToken: String,
    val keyId: String,
    val childSSOId: Long,
    val deviceId: String?,
)
