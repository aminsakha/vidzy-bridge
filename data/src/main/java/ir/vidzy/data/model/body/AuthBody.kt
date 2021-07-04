package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName
import java.util.*

data class RequestOTPBody(
    @SerializedName("deviceUid")
    val uid: String = UUID.randomUUID().toString(),
    @SerializedName("mobileNumber")
    val mobileNumber: String,
    @SerializedName("childName")
    val childName: String
)

data class ConfirmOTPBody(
    @SerializedName("code")
    val code: String,
    @SerializedName("keyId")
    val keyId: String,
    @SerializedName("mobileNumber")
    val mobileNumber: String
)

data class RefreshTokenBody(
    val refreshToken: String
)

data class RevokeTokenBody(
    val refreshToken: String
)