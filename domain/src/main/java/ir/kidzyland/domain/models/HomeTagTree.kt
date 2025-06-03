package ir.kidzyland.domain.models

data class HomeTagTree(
    val id: Int,
    val name: String?,
    val displayName: String?,
    val image : String?,
    val iconSquare : String?,
    val children: List<HomeTagTree>?,
    val code: String?,
    val level: Int?,
    val order: String?,
)
