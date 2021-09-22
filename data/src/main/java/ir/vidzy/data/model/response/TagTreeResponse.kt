package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class TagTreeResponse(
    val id: Long,
    @SerializedName("name")
    val tagName: String,
    @SerializedName("showName")
    val displayName: String?
)