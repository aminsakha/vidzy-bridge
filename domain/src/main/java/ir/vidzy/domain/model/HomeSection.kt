package ir.vidzy.domain.model

data class HomeSection(
    val title: String,
    val englishTagName: String,
    val categoryImageHash: String?,
    val items: List<HomeProduct>,
    val type: HomeProductType,
)
