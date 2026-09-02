package ir.vidzy.app.feature.videoslist.model

enum class VideoListType(val value: String) {
    CHARACTER("character"), SEASON("season"), TGA("tag"), NONE("none")
}

fun String.toVideoListType(): VideoListType =
    when (this) {
        "character" -> VideoListType.CHARACTER
        "season" -> VideoListType.SEASON
        "tag" -> VideoListType.TGA
        else -> VideoListType.NONE
    }
