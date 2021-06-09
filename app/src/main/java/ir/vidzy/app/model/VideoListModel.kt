package ir.vidzy.app.model

data class VideoListModel(val title: String, val imageHash: String, val videos: MutableList<VideoModel>) {
}