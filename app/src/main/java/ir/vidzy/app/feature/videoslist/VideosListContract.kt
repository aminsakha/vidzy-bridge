package ir.vidzy.app.feature.videoslist

import ir.vidzy.app.feature.videoslist.model.VideoListType

object VideosListContract {

    data class State(
        val isLoading: Boolean = false,
        val name: String = "",
        val id: Long = 0,
        val tags: List<String> = emptyList(),
        val pageNumber: Int = 1,
        val hasMoreVideos: Boolean = true,
        val screenType: VideoListType = VideoListType.NONE
    )

    sealed interface Action {
        data class OnLaunch(
            val type: VideoListType,
            val name: String,
            val id: Long,
            val tags: List<String>
        ) : Action
    }

    sealed interface Effect {

    }
}