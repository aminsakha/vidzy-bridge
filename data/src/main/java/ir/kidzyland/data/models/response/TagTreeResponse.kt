package ir.kidzyland.data.models.response

data class TagTreeResponse(
    val entities: List<TagTreeItem>?
)

data class TagTreeItem(
    val id: Int,
    val children: List<Children>?,
    val code: String?,
    val displayName: String?,
    val image : String?,
    val icon : String?,
    val level: Int?,
    val name: String?,
    val order: String?,
)

data class Children(
    val id: Int,
    val code: String?,
    val displayName: String?,
    val level: Int?,
    val name: String?,
    val order: String?,
)