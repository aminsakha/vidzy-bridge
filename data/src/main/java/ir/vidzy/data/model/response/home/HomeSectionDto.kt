package ir.vidzy.data.model.response.home

import com.google.gson.annotations.SerializedName

data class HomeSectionDto(
    @SerializedName("title") val title: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("typeId") val typeId: String?,
    @SerializedName("showMore") val showMore: Boolean?,
    @SerializedName("tagName") val tagName: String?,
    @SerializedName("entities") val entities: List<HomeSectionEntityDto>?,
)
