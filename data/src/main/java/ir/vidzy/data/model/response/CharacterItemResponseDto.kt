package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName

data class CharacterItemResponseDto(
    @SerializedName("order")
    val order: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("imageHash")
    val image: String
)