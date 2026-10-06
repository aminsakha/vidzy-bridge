package ir.vidzy.tv.common.component.model

import androidx.media3.exoplayer.offline.Download
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import ir.vidzy.downloader.DownloadMetadata
import ir.vidzy.downloader.getEntityId
import ir.vidzy.tv.common.model.VideoModel

data class VideoItemModel(
    val videoId: Long,
    val image: String?,
    val title: String,
    val type: ProductType?,
    var videoHash: String?,
    val bannerLink: String? = null,
    val desktopCover: String?
)

fun HomeProduct.toVideoItemModel(): VideoItemModel =
    VideoItemModel(
        videoId = entityId,
        image = thumbnail,
        title = name,
        videoHash = videoHash,
        type = type,
        bannerLink = link,
        desktopCover = desktopCover
    )

fun VideoModel.toVideoItemModel(): VideoItemModel =
    VideoItemModel(
        videoId = entityId,
        image = image,
        title = title,
        videoHash = videoHash,
        type = type,
        desktopCover = desktopCover
    )

fun Video.toVideoItemModel(): VideoItemModel =
    VideoItemModel(
        videoId = entityId,
        image = thumbnail,
        title = name,
        videoHash = videoHash,
        type = type,
        desktopCover = desktopCover
    )

internal fun Character.toVideoItemModel(): VideoItemModel =
    VideoItemModel(
        videoId = 1,
        image = image,
        title = title,
        videoHash = null,
        type = ProductType.Character,
        desktopCover = null
    )

internal fun Season.toVideoItemModel(): VideoItemModel =
    VideoItemModel(
        videoId = entityId,
        image = thumbnail,
        title = name,
        videoHash = null,
        type = type,
        desktopCover = desktopCover
    )

internal fun Download.toVideoItemModel(): VideoItemModel {
    val metadata = DownloadMetadata.fromRequestData(this.request.data)
    return VideoItemModel(
        videoId = metadata?.entityId ?: getEntityId(),
        image = metadata?.thumbnail,
        title = metadata?.title ?: "",
        videoHash = metadata?.videoHash ?: "",
        type = ProductType.Film,
        desktopCover = null
    )
}
