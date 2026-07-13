package ir.vidzy.app.feature.download

import ir.vidzy.app.feature.download.model.DownloadVideoItemModel
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object DownloadContract {

    data class State(
        val videosList: ImmutableList<DownloadVideoItemModel> = persistentListOf(),
        val downloadingVideo: DownloadVideoItemModel? = null
    ) {
        val isEmptyList = videosList.isEmpty()
    }

    sealed interface Action {
        data object GetAllDownloads : Action
        data class RemoveDownloadVideo(val video: DownloadVideoItemModel) : Action
        data class PauseDownloadVideo(val video: DownloadVideoItemModel) : Action
        data class ResumeDownloadVideo(val video: DownloadVideoItemModel) : Action
        data class OpenDownloadedVideo(val id: Long, val video: DownloadVideoItemModel) : Action
    }

    sealed interface Effect {
        data class NavigateOfflineVideoScreen(val video: VideoUiModel) : Effect
    }

}