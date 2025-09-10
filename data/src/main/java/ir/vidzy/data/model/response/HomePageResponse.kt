package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class HomePageListItem(
    @SerializedName("orderNumber")
    val order: Int,
    @SerializedName("listType")
    val type: String,
    @SerializedName("persianListName")
    val title: String,
    @SerializedName("products")
    val videos: MutableList<VideoItem>?
)


data class HomePageItem(
    @SerializedName("orderNumber")
    val order: Int,
    @SerializedName("listType")
    val type: String,
    @SerializedName("persianListName")
    val title: String,
    @SerializedName("englishListName")
    val englishTitle: String,
    @SerializedName("entities")
    val homeItems: MutableList<HomeItem>?,
    @SerializedName("imageHash")
    val categoryImageHash:String?
)