package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.Character

data class CharacterItemDto(
    @SerializedName("order")
    val order: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("imageHash")
    val image: String
)

internal fun CharacterItemDto.toDomain(): Character {
    return Character(title = title, image = image)
}
