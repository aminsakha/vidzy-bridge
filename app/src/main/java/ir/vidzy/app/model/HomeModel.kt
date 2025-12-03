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
    val categoryImageHash: String?,
    val items: MutableList<HomeModel>,
    val type: HomeProductType
) {

    fun isCharacterGroup(): Boolean = type == HomeProductType.Characters

    fun isFilmOrSerialGroup(): Boolean =
        type == HomeProductType.Films || type == HomeProductType.Serials

    fun isFilmGroup() = type == HomeProductType.Films

    fun isSerialGroup() = type == HomeProductType.Serials
}
