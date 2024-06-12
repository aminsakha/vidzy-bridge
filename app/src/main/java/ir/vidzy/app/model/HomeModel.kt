package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import kotlinx.android.parcel.Parcelize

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
    var hasSubscription: Boolean,
    var isFaved: Boolean,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val order: Long,
    val ageRange: Int?,
    val publishYear: Long?,
) : Parcelable {

    fun isPremium(): Boolean = price > 0

    fun isLocked(): Boolean = isPremium() && !hasSubscription

    fun isVideo(): Boolean = type == ProductType.Episode || type == ProductType.Film

    fun isSeason(): Boolean = type == ProductType.Season

    fun isSerial(): Boolean = type == ProductType.Serial

}

data class HomeGroupModel(
    val title: String,
    val items: MutableList<HomeModel>,
    val type: HomeProductType
) {

    fun isBannerGroup(): Boolean = type == HomeProductType.Banners

    fun isCharacterGroup(): Boolean = type == HomeProductType.Characters

    fun isFilmOrSerialGroup(): Boolean =
        type == HomeProductType.Films || type == HomeProductType.Serials

    fun isFilmGroup() = type == HomeProductType.Films

    fun isSerialGroup() = type == HomeProductType.Serials


}


class HomeErrorModel(val errorMessage: String, val errorCode: Int)