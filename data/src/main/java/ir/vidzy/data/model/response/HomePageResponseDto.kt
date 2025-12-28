package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class HomePageListItemDto(
    @SerializedName("orderNumber")
    val order: Int,
    @SerializedName("listType")
    val type: String,
    @SerializedName("persianListName")
    val title: String,
    @SerializedName("products")
    val videos: MutableList<VideoItemResponseDto>?
)


data class HomePageItemResponseDto(
    @SerializedName("orderNumber")
    val order: Int,
    @SerializedName("listType")
    val type: String,
    @SerializedName("persianListName")
    val persianTitle: String,
    @SerializedName("englishListName")
    val englishTitle: String,
    @SerializedName("entities")
    val homeItems: MutableList<HomeItemDto>?,
    @SerializedName("imageHash")
    val categoryImageHash:String?
)