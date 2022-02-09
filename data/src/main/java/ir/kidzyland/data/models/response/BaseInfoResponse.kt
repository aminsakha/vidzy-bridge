package ir.kidzyland.data.models.response

import com.squareup.moshi.Json


data class BaseInfoResponse(
    @field:Json(name = "entities")
    val contents: MutableList<ContentItem>
)

data class ContentItem(
    val id: Int,
    val fields: BaseInfoItem
)

data class BaseInfoItem(
    val content: FieldValue
)