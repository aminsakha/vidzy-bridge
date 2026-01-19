package ir.vidzy.tv.coreUi.component.model

import ir.tonyodev.fetch2.Download
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Home
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import ir.vidzy.tv.coreUi.download.DownloadForegroundService
import ir.vidzy.tv.coreUi.model.SerialModel
import ir.vidzy.tv.coreUi.model.VideoModel

data class VideoItemModel(
    val videoId: Long,
    val image: String?,
    val title: String,
    val order: Long?,
    val type: ProductType?,
    var videoHash: String?
)

fun Home.toVideoItemModel(): VideoItemModel = VideoItemModel(
    videoId = entityId,
    image = thumbnail,
    title = name,
    order = order,
    videoHash = videoHash,
    type = type
)

fun VideoModel.toVideoItemModel(): VideoItemModel = VideoItemModel(
    videoId = entityId,
    image = image,
    title = title,
    order = order,
    videoHash = videoHash,
    type = type
)

fun Video.toVideoItemModel(): VideoItemModel = VideoItemModel(
    videoId = entityId,
    image = thumbnail,
    title = name,
    order = order,
    videoHash = videoHash,
    type = type
)

fun SerialModel.toVideoItemModel(): VideoItemModel = VideoItemModel(
    videoId = id,
    image = image,
    title = name,
    order = null,
    videoHash = null,
    type = ProductType.Serial
)

internal fun Character.toVideoItemModel(): VideoItemModel = VideoItemModel(
    videoId = 1,
    image = image,
    title = title,
    order = null,
    videoHash = null,
    type = ProductType.Character
)

internal fun Season.toVideoItemModel(): VideoItemModel = VideoItemModel(
    videoId = entityId,
    image = thumbnail,
    title = name,
    order = null,
    videoHash = null,
    type = type
)

internal fun Download.toVideoItemModel(): VideoItemModel = VideoItemModel(
    videoId = extras.getString(DownloadForegroundService.ENTITY_ID, "1").toLong(),
    image = extras.getString(DownloadForegroundService.THUMBNAIL, ""),
    title = tag ?: "",
    order = 0,
    videoHash = extras.getString(DownloadForegroundService.VIDEO_HASH, ""),
    type = extras.getString(DownloadForegroundService.VIDEO_TYPE, "Film").toProductType()
)

internal fun String.toProductType(): ProductType = when (this) {
    "Film" -> ProductType.Film
    "Season" -> ProductType.Season
    "Banner" -> ProductType.Banner
    "Character" -> ProductType.Character
    "Episode" -> ProductType.Episode
    "Serial" -> ProductType.Serial
    else -> ProductType.Film
}
