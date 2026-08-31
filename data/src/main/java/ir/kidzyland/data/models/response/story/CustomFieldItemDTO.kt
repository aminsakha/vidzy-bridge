package ir.kidzyland.data.models.response.story

import com.google.gson.annotations.SerializedName

data class CustomFieldItemDTO(
    @SerializedName("fieldName") val name: String,
    @SerializedName("fieldValue") val value: String?,
)
