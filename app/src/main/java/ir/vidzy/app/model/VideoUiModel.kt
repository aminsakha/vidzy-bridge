package ir.vidzy.app.model

import android.os.Parcelable
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.app.feature.download.model.DownloadUiModel
import ir.vidzy.app.feature.download.model.toDownloadUiModel
import ir.vidzy.app.util.extension.keepSubstringAfterDelimiter
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import ir.vidzy.downloader.DownloadMetadata
import ir.vidzy.downloader.getEntityId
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
    val download: DownloadUiModel?,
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
        download = null,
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
    )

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
        description = null,
        download = null,
    )
}

internal fun Download.toVideoUiModel(): VideoUiModel {
    val metadata = DownloadMetadata.fromRequestData(this.request.data)
    return VideoUiModel(
        entityId = metadata?.entityId ?: getEntityId(),
        image = metadata?.thumbnail,
        title = metadata?.title ?: "",
        videoHash = metadata?.videoHash ?: "",
        type = ProductType.Film,
        postId = 0,
        isFaved = false,
        ageRange = 0,
        duration = 0,
        description = null,
        download = this.toDownloadUiModel(),
    )
}
