package ir.kidzyland.data.models.response


data class BaseInfoResponse(
    val entities: MutableList<ContentItem>
)

data class ContentItem(
    val id: Int,
    val fields: BaseInfoItem
)

data class BaseInfoItem(
    val content: FieldValue
)