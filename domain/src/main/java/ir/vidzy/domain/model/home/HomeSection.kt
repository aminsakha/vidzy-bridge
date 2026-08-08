package ir.vidzy.domain.model.home

data class HomeSection(
    val title: String,
    val type: HomeSectionType,
    val typeId: String,
    val showMore: Boolean,
    val tagName: String?,
    val entities: List<HomeSectionEntity>,
)
