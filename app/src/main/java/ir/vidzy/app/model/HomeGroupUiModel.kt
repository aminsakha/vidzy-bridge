package ir.vidzy.app.model

import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.HomeSection

data class HomeGroupUiModel(
    val title: String,
    val englishTagName: String,
    val categoryImageHash: String?,
    val items: MutableList<HomeUiModel>,
    val type: HomeProductType,
) {

    private fun hasItems() = items.isNotEmpty()

    fun isCharacterGroup(): Boolean = type == HomeProductType.Characters

    fun isFilmGroup() = type == HomeProductType.Films

    fun isSerialGroup() = type == HomeProductType.Serials

    fun isBannerGroup() = type == HomeProductType.Banners

    fun isOtherGroup() = type == HomeProductType.Others

    fun showMoreTags(): List<String> =
        englishTagName.trim().takeIf { it.isNotEmpty() }?.let { listOf(it) } ?: emptyList()

    fun supportsShowMore(): Boolean =
        when {
            !hasItems() -> false
            isCharacterGroup() -> false
            isBannerGroup() -> false
            isFilmGroup() || isSerialGroup() -> true
            isOtherGroup() -> showMoreTags().isNotEmpty()
            else -> false
        }
}

fun HomeSection.toPresentation(): HomeGroupUiModel {
    return HomeGroupUiModel(
        title = title,
        englishTagName = englishTagName,
        categoryImageHash = categoryImageHash,
        items = items.map { it.toPresentation() }.toMutableList(),
        type = type,
    )
}
