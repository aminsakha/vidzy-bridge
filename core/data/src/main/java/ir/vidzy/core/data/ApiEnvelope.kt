package ir.vidzy.core.data

import com.google.gson.annotations.SerializedName

data class ApiEnvelope<T>(
    @SerializedName("hasError") val hasError: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("result") val result: T?,
)
