package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName
import java.util.*

data class RequestOTPBody(
    val mobileNumber: String,
    @SerializedName("username")
    val userName: String,
    val keyId: String?
)

data class ConfirmOTPBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String,
    val deviceId: String?
)