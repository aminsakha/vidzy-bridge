package ir.kidzyland.data.models.response



data class HomeTagTreeItem(
    val id: Int,
    val children: List<HomeTagTreeItem>?,
    val image: String?,
    val icon: String?,
    val level: Int?,
    val name: String?,
    val content: String?,
    val description: String?,
    val order: String?,
)
