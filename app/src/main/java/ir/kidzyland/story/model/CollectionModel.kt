package ir.kidzyland.story.model

data class CollectionModel(
     val id: Long,
     val entityId: Long,
     val price: String?,
     val previewImage: String?,
     val persianName: String?,
     val coverImage: String?,
     var selected : Boolean = false
)