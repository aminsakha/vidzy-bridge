package ir.vidzy.tv.coreUi.model

import android.os.Parcelable
import ir.vidzy.domain.model.DownloadState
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
    var downloadLink: String?,
    val downloadState: DownloadStateUiModel?,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var downloadId: Int? = 0,
    var percentDownloaded: Float = 0f,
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

internal fun DownloadState.toPresentation(): DownloadStateUiModel =
    when (this) {
        DownloadState.DOWNLOAD_COMPLETED -> DownloadStateUiModel.DOWNLOAD_COMPLETED
        DownloadState.IS_DOWNLOADING -> DownloadStateUiModel.IS_DOWNLOADING
        DownloadState.IS_PAUSED -> DownloadStateUiModel.IS_PAUSED
        DownloadState.HAS_ERROR -> DownloadStateUiModel.HAS_ERROR
    }

internal fun DownloadStateUiModel.toDomain(): DownloadState =
    when (this) {
        DownloadStateUiModel.DOWNLOAD_COMPLETED -> DownloadState.DOWNLOAD_COMPLETED
        DownloadStateUiModel.IS_DOWNLOADING -> DownloadState.IS_DOWNLOADING
        DownloadStateUiModel.IS_PAUSED -> DownloadState.IS_PAUSED
        DownloadStateUiModel.HAS_ERROR -> DownloadState.HAS_ERROR
    }
