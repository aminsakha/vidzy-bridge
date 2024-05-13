package ir.kidzyland.domain.models

data class TagTree(
    val id: Int,
    val name: String?,
    val displayName: String?,
    val image : String?,
    val iconSquare : String?,
    val children: List<Tag>?,
    val code: String?,
    val level: Int?,
    val order: String?,
)

data class Tag(
    val id: Int,
    val code: String?,
    val displayName: String?,
    val level: Int?,
    val name: String?,
    val order: String?,
)