package ir.kidzyland.domain.models.story

data class CategoryDetails(
    val name: String,
    val categoryFilters: List<CategoryFilter>,
) {
    data class CategoryFilter(
        val id: Long,
        val name: String,
    )
}
