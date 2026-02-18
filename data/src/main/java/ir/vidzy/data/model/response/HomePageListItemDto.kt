package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.VideoSection

data class HomePageListItemDto(
    @SerializedName("orderNumber")
    val order: Int,
    @SerializedName("listType")
    val type: String,
    @SerializedName("persianListName")
    val title: String,
    @SerializedName("products")
    val videos: MutableList<VideoItemDto>?
)

internal fun HomePageListItemDto.toDomain(): VideoSection {
    return VideoSection(
        title,
        items = videos?.map { it.toDomain() } ?: kotlin.run { arrayListOf() })
}
