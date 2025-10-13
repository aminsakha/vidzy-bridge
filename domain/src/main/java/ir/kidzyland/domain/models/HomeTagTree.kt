package ir.kidzyland.domain.models

data class HomeTagTree(
    val id: Long,
    val name: String?,
    val displayName: String?,
    val image : String?,
    val iconSquare : String?,
    val children: List<HomeTagTree>?,
    val level: Int?,
    val order: String?,
)
