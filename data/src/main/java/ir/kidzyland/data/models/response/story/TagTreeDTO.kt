package ir.kidzyland.data.models.response.story

data class TagTreeDTO(
    val id: Int,
    val name: String,
    val code: String,
    val level: Int?,
    val enable: Boolean?,
    val children: List<TagTreeDTO>?,
    val siblingOrder: Any?
)
