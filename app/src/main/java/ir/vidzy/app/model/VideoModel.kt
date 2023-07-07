package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.ProductType
import kotlinx.android.parcel.Parcelize

/**
 * Could be a season's episode or a film
 */

@Parcelize
data class VideoModel(
    val entityId: Long,
    val postId: Long,
    val type: ProductType,
    val title: String,
    val image: String?,
    var videoHash: String?,
    val price: Int,
    var hasSubscription: Boolean,
    var isFaved: Boolean,
    val ageRange: Int?,
    val publishYear: Long?,
    val order: Long,
    val duration: Int?,
    var offlineUrl :String?
) : Parcelable {

    fun isPremium(): Boolean = price > 0

    fun isLocked(): Boolean = isPremium() && !hasSubscription

    fun isVideo(): Boolean = type == ProductType.Episode || type == ProductType.Film

    fun isSeason(): Boolean = type == ProductType.Season

    fun isSerial(): Boolean = type == ProductType.Serial

}

data class VideoGroupModel(val title: String, val items: MutableList<VideoModel>)

class VideoErrorModel(val errorMessage: String, val errorCode: Int)