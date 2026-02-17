package ir.vidzy.app.model

import android.os.Parcelable
import ir.tonyodev.fetch2.Download
import ir.tonyodev.fetch2.Status
import ir.vidzy.app.util.downloader.DownloadForegroundService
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
    val extras = this.extras
    val state = when (this.status) {
        Status.DOWNLOADING -> {
            DownloadStateUiModel.IS_DOWNLOADING
        }

        Status.QUEUED -> {
            DownloadStateUiModel.IS_DOWNLOADING
        }

        Status.COMPLETED -> {
            DownloadStateUiModel.DOWNLOAD_COMPLETED
        }

        Status.PAUSED -> {
            DownloadStateUiModel.IS_PAUSED
        }

        Status.FAILED -> {
            DownloadStateUiModel.HAS_ERROR
        }

        else -> {
            DownloadStateUiModel.IS_PAUSED
        }
    }
    return VideoUiModel(
        postId = 0,
        entityId = extras.getString(DownloadForegroundService.ENTITY_ID, "1").toLong(),
        type = ProductType.Film,
        image = extras.getString(DownloadForegroundService.THUMBNAIL, ""),
        videoHash = extras.getString(DownloadForegroundService.VIDEO_HASH, ""),
        title = tag ?: "",
        isFaved = false,
        ageRange = null,
        duration = null,
        description = null,
        downloadState = state,
        downloadedBytes = downloaded,
        size = total,
        downloadLink = url,
        downloadId = extras.getString(DownloadForegroundService.DOWNLOAD_ID, "0").toInt(),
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
