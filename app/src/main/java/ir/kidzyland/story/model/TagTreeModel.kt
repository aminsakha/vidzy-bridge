package ir.kidzyland.story.model


data class TagTreeModel(
    val id: Int,
    val name: String?,
    val displayName: String?,
    val image : String?,
    val children: List<TagModel>?,
    val code: String?,
    val level: Int?,
    val order: String?,
    var selected : Boolean = false
)

data class TagModel(
    val id: Int,
    val code: String?,
    val displayName: String?,
    val level: Int?,
    val name: String?,
    val order: String?,
    var selected : Boolean = false
)