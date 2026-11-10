package ir.kidzyland.data.models.body

import com.google.gson.annotations.SerializedName

data class ClientMessageBody(
    val type: String,
    val client: String,
    @SerializedName("appVersion") val appVersion: String,
    @SerializedName("osVersion") val osVersion: String,
    @SerializedName("android_version") val androidVersion: Int,
    @SerializedName("device_model") val deviceModel: String,
    @SerializedName("device_brand") val deviceBrand: String,
    val metadata: Map<String, Any?>,
)
