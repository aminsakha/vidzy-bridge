package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.app.util.extension.keepSubstringAfterDelimiter
import ir.vidzy.domain.model.ProductType
import kotlinx.parcelize.Parcelize

/**
 * Could be a season's episode or a film
 */

enum class DownloadState(val value: Int) {
    DOWNLOAD_COMPLETED(0),
    IS_DOWNLOADING(1),
    IS_PAUSED(2),
    HAS_ERROR(3)
}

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
    val publishYear: Long?,
    val order: Long,
    val duration: Int?,
    val description:String?,
    var downloadLink: String?,
    val downloadState: DownloadState?,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var downloadId: Int? = 0
) : Parcelable {

    fun isDownloaded() = downloadState == DownloadState.DOWNLOAD_COMPLETED


    fun isVideo(): Boolean = type == ProductType.Episode || type == ProductType.Film

    fun isCollection(): Boolean = type == ProductType.Serial

    fun isFilm(): Boolean = type == ProductType.Film

    fun isSeason(): Boolean = type == ProductType.Season

    fun isSerial(): Boolean = type == ProductType.Serial

    fun isEpisodeOrSeason() = type == ProductType.Season || type == ProductType.Episode

    fun getVideoName(): String = title.substringBefore("فصل").replace("-", " ")

    fun getVideoDetail(): String = title.keepSubstringAfterDelimiter("فصل").replace("-", " ")

    fun getVideoEpisode(): String = title.keepSubstringAfterDelimiter("قسمت").replace("-", " ")

}

data class VideoGroupModel(val title: String, val items: MutableList<VideoModel>)

class VideoErrorModel(val errorMessage: String, val errorCode: Int)