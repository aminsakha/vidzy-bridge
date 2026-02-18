package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName
import java.util.UUID

data class RequestOtpParentBody(
    @SerializedName("deviceUid")
    val uid: String = UUID.randomUUID().toString(),
    @SerializedName("mobileNumber")
    val mobileNumber: String
)
