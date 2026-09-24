package ir.vidzy.tv.common.model

import android.os.Parcelable
import ir.vidzy.domain.model.ProductType
import kotlinx.parcelize.Parcelize

/** Could be a season's episode or a film */
@Parcelize
data class VideoModel(
    val entityId: Long,
    val postId: Long,
    val type: ProductType,
    val title: String,
    val image: String?,
    var videoHash: String?,
    var isFaved: Boolean,
    val ageRange: Int?,
    val duration: Int?,
    var offlineUrl: String?,
    val description: String?,
    val desktopCover: String?
) : Parcelable {

    fun isVideo(): Boolean = type == ProductType.Episode || type == ProductType.Film

    fun isCollection(): Boolean = type == ProductType.Serial

    fun isFilm(): Boolean = type == ProductType.Film

    fun isSeason(): Boolean = type == ProductType.Season

    fun isSerial(): Boolean = type == ProductType.Serial

    fun isEpisodeOrSeason() = type == ProductType.Season || type == ProductType.Episode

    fun getVideoName(): String = title.substringBefore("فصل").replace("-", " ")
}

data class VideoGroupModel(val title: String, val items: MutableList<VideoModel>)
