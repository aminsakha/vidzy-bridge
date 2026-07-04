package ir.vidzy.app.model

import ir.vidzy.app.util.extension.keepSubstringAfterDelimiter
import ir.vidzy.domain.model.Season

data class SeasonUiModel(
    val id: Long,
    val title: String,
    val image: String?,
    val episodes: List<VideoUiModel>?,
) {

    fun getSerialName() = this.title.substringBefore("فصل").replace("-", " ")

    fun getSeasonName() = this.title.keepSubstringAfterDelimiter("فصل").replace("-", " ")
}

fun Season.toPresentation(): SeasonUiModel {
    return SeasonUiModel(
        id = entityId,
        title = name,
        image = thumbnail,
        episodes = episodes?.map { it.toPresentation() },
    )
}
