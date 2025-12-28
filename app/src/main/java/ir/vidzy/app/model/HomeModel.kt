package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import kotlinx.parcelize.Parcelize

@Parcelize
data class HomeModel(
    val entityId: Long,
    val postId: Long,
    val type: ProductType,
    val title: String,
    val image: String?,
    var videoHash: String?,
    val price: Int,
    var isFaved: Boolean,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val order: Long,
    val ageRange: Int?,
    val publishYear: Long?,
    val description: String?
) : Parcelable

data class HomeGroupModel(
    val title: String,
    val englishTagName: String,
    val categoryImageHash: String?,
    val items: MutableList<HomeModel>,
    val type: HomeProductType
) {

    private fun hasItems() = items.isNotEmpty()

    fun isCharacterGroup(): Boolean = type == HomeProductType.Characters

    fun isFilmGroup() = type == HomeProductType.Films

    fun isSerialGroup() = type == HomeProductType.Serials

    fun isBannerGroup() = type == HomeProductType.Banners

    fun isOtherGroup() = type == HomeProductType.Others

    fun showMoreTags(): List<String> =
        englishTagName.trim().takeIf { it.isNotEmpty() }?.let { listOf(it) } ?: emptyList()

    fun supportsShowMore(): Boolean = when {
        !hasItems() -> false
        isCharacterGroup() -> false
        isBannerGroup() -> false
        isFilmGroup() || isSerialGroup() -> true
        isOtherGroup() -> showMoreTags().isNotEmpty()
        else -> false
    }
}
