package ir.vidzy.app.model

import android.os.Parcelable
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
        download = download?.toDownloadUiModel(),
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
        download = download?.toDownload(),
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
