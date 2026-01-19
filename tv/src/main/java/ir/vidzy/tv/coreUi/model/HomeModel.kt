package ir.vidzy.tv.coreUi.model

import android.os.Parcelable
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.parcelize.Parcelize

/**
 * Could be a season's episode or a film
 */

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
) : Parcelable {


    fun isVideo(): Boolean = type == ProductType.Episode || type == ProductType.Film

    fun isSeason(): Boolean = type == ProductType.Season

    fun isSerial(): Boolean = type == ProductType.Serial

}

data class HomeGroupModel(
    val title: String,
    val englishTagName: String,
    val categoryImageHash: String?,
    val items: ImmutableList<VideoItemModel>,
    val type: HomeProductType
) {

    fun isBannerGroup(): Boolean = type == HomeProductType.Banners

    fun isCharacterGroup(): Boolean = type == HomeProductType.Characters

    fun isFilmOrSerialGroup(): Boolean =
        type == HomeProductType.Films || type == HomeProductType.Serials

    fun isFilmGroup() = type == HomeProductType.Films

    fun isSerialGroup() = type == HomeProductType.Serials

    fun getTags(): List<String> =
        englishTagName.trim().takeIf { it.isNotEmpty() }?.let { listOf(it) } ?: emptyList()

}


class HomeErrorModel(val errorMessage: String, val errorCode: Int)