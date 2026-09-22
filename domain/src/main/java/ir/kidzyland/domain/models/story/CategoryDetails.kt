package ir.kidzyland.domain.models.story

data class CategoryDetails(
    val name: String,
    val children: List<Child>,
) {
    data class Child(
        val id: Long,
        val name: String,
    )
}
