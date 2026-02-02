package ir.kidzyland.domain.models.story

data class Category(
    val id: Long,
    val name: String?,
    val displayName: String?,
    val image : String?,
    val iconSquare : String?,
    val children: List<Category>?,
    val level: Int?,
    val order: String?,
)