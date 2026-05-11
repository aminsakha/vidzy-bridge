package ir.vidzy.app.model

import android.net.Uri
import android.os.Parcelable
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadProgress
import androidx.media3.exoplayer.offline.DownloadRequest
import ir.vidzy.app.util.extension.keepSubstringAfterDelimiter
import ir.vidzy.domain.model.DownloadState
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
    var downloadId: Int? = 0,
    var percentDownloaded: Float = 0f,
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
        ageRange = ageRange,
        duration = duration,
        description = description,
        downloadId = downloadId,
        size = size,
        downloadedBytes = downloadedBytes,
        downloadState = downloadState?.toPresentation(),
        downloadLink = downloadLink,
        percentDownloaded = percentDownloaded,
    )
}

fun VideoUiModel.toDomain(): Video =
    Video(
        postId = postId,
        entityId = entityId,
        type = type,
        name = title,
        thumbnail = image,
        videoHash = videoHash,
        isFaved = isFaved,
        ageRange = ageRange,
        duration = duration,
        description = description,
        downloadId = downloadId,
        size = size,
        downloadedBytes = downloadedBytes,
        downloadState = downloadState?.toDomain(),
        downloadLink = downloadLink,
        percentDownloaded = percentDownloaded,
    )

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

fun VideoUiModel.toDownload(): Download {

    val request =
        DownloadRequest.Builder(entityId.toString(), Uri.parse(downloadLink))
            .setMimeType("video/mp4")
            .setData(title.toByteArray())
            .build()

    val now = System.currentTimeMillis()

    return Download(
        request,
        Download.STATE_QUEUED,
        now,
        now,
        size ?: 0,
        downloadedBytes?.toInt() ?: 0,
        0,
        DownloadProgress(),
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
