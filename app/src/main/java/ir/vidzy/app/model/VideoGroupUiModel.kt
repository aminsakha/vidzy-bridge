package ir.vidzy.app.model

import ir.vidzy.domain.model.VideoSection

data class VideoGroupUiModel(val title: String, val items: MutableList<VideoUiModel>)

fun VideoSection.toPresentation(): VideoGroupUiModel {
    return VideoGroupUiModel(
        title = title,
        items = items.map { it.toPresentation() }.toMutableList(),
    )
}
