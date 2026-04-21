package ir.vidzy.app.model

import android.os.Parcelable
import androidx.media3.common.C
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.app.util.downloader.DownloadMetadata
import ir.vidzy.app.util.downloader.getEntityId
import ir.vidzy.app.util.extension.keepSubstringAfterDelimiter
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import kotlinx.parcelize.Parcelize

@Parcelize
data class VideoUiModel(
    val entityId: Long,
    val postId: Long,
    val type: ProductType,
    val title: String,
    val image: String?,
    var videoHash: String?,
    var isFaved: Boolean,
    val ageRange: Int?,
    val duration: Int?,
    val description: String?,
    var downloadLink: String?,
    val downloadState: DownloadStateUiModel?,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var downloadId: Int? = 0
) : Parcelable {


    fun isVideo(): Boolean = type == ProductType.Episode || type == ProductType.Film

    fun isCollection(): Boolean = type == ProductType.Serial

    fun isFilm(): Boolean = type == ProductType.Film

    fun isSeason(): Boolean = type == ProductType.Season

    fun isSerial(): Boolean = type == ProductType.Serial

    fun getVideoName(): String = title.substringBefore("فصل").replace("-", " ")

    fun getVideoDetail(): String = title.keepSubstringAfterDelimiter("فصل").replace("-", " ")

    fun getVideoEpisode(): String = title.keepSubstringAfterDelimiter("قسمت").replace("-", " ")

}


fun Video.toPresentation(): VideoUiModel {
    return VideoUiModel(
        postId = postId,
        entityId = entityId,
        type = type,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        isFaved = isFaved,
        ageRange = ageRange, duration = duration,
        description = description,
        downloadId = null,
        size = null, downloadedBytes = null, downloadState = null, downloadLink = null
    )
}

fun Download.toPresentation(): VideoUiModel {
    val metadata = DownloadMetadata.fromRequestData(this.request.data)
    val state =
        when (this.state) {
            Download.STATE_DOWNLOADING,
            Download.STATE_QUEUED,
            Download.STATE_RESTARTING -> {
                DownloadStateUiModel.IS_DOWNLOADING
            }

            Download.STATE_COMPLETED -> {
                DownloadStateUiModel.DOWNLOAD_COMPLETED
            }

            Download.STATE_STOPPED -> {
                DownloadStateUiModel.IS_PAUSED
            }

            Download.STATE_FAILED -> {
                DownloadStateUiModel.HAS_ERROR
            }

            else -> {
                DownloadStateUiModel.IS_PAUSED
            }
        }

    val totalSize = if (this.contentLength == C.LENGTH_UNSET.toLong()) 0L else this.contentLength

    return VideoUiModel(
        postId = 0,
        entityId =  metadata?.entityId ?: getEntityId(),
        type = ProductType.Film,
        image = metadata?.thumbnail,
        videoHash = metadata?.videoHash?: "",
        title = metadata?.title ?: "",
        isFaved = false,
        ageRange = null,
        duration = null,
        description = null,
        downloadState = state,
        downloadedBytes = bytesDownloaded,
        size = totalSize,
        downloadLink = request.uri.toString(),
        downloadId = null,
    )
}

fun HomeUiModel.toVideoModel(): VideoUiModel {
    return VideoUiModel(
        entityId = entityId,
        postId = postId,
        type = type,
        title = title,
        image = image,
        videoHash = videoHash,
        isFaved = isFaved,
        ageRange,
        null,
        downloadLink = null,
        description = null,
        downloadState = null,
        downloadedBytes = null,
        size = null,
        downloadId = null,
    )
}
