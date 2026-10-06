package ir.vidzy.data.model.response.home

import com.google.gson.annotations.SerializedName

data class HomeSectionEntityDto(
    @SerializedName("entityId") val entityId: Long?,
    @SerializedName("title") val title: String?,
    @SerializedName("imageHash") val imageHash: String?,
    @SerializedName("backgroundHash") val backgroundHash: String?,
    @SerializedName("landscapeImageHash") val landscapeImageHash: String?,
    @SerializedName("posterImageHash") val posterImageHash: String?,
    @SerializedName("thumbnailImageHash") val thumbnailImageHash: String?,
)
