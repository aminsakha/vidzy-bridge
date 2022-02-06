package ir.kidzyland.data.models.body

import com.squareup.moshi.Json


data class FavPostBody(
    @Json(name = "id")
    val postId: Int
)