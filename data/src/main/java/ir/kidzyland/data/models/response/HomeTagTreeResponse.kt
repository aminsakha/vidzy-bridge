package ir.kidzyland.data.models.response



data class HomeTagTreeItem(
    val id: Int,
    val children: List<HomeTagTreeItem>?,
    val preview: String?,
    val icon: String?,
    val level: Int?,
    val name: String?,
    val content: String?,
    val description: String?,
    val order: String?,
)
