package ir.kidzyland.data.models.response

data class CollectionListResponse(
    val entities: List<CollectionItem>
)

data class CollectionItem(
    val id: Long,
    val entityId: Long,
    val fields: CollectionFields,
    val tags: List<String>?,
)

data class CollectionFields(
    val price: FieldValue?,
    val previewImage: FieldValue?,
    val persianName: FieldValue?,
    val coverImage: FieldValue?,
)
