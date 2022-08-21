package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName
import java.util.*

data class RequestOTPBody(
    val mobileNumber: String,
    @SerializedName("username")
    val userName: String,
    val keyId: String?
)


data class RequestOTPParenBody(
    @SerializedName("deviceUid")
    val uid: String = UUID.randomUUID().toString(),
    @SerializedName("mobileNumber")
    val mobileNumber: String
)

data class ConfirmOTPBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String,
    val deviceId: String?
)

data class ConformOtpForParentBody(
    val code: String,
    val keyId: String,
    val mobileNumber: String
)

data class ChildLoginBody(
    val mobile: String,
    val parentIdToken: String,
    val keyId: String,
    val childSSOId: Long,
    val deviceId: String?,
)

data class CreateChildBody(
    val mobile:String,
    val parentIdToken : String,
    val keyId :String,
    val deviceId: String?,
    val nickname: String?,
    val avatar: String?,
    val age: Int,
    val gender: Int?
)