package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class CharacterItem(
    @SerializedName("order")
    val order: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("imageHash")
    val image: String
)