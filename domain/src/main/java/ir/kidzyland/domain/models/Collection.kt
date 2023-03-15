package ir.kidzyland.domain.models

data class Collection(
     val id: Long,
     val entityId: Long,
     val price: String?,
     val previewImage: String?,
     val persianName: String?,
     val coverImage: String?,
)