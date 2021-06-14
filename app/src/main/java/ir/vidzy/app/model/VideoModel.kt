package ir.vidzy.app.model

data class VideoModel(val id: Long, val title: String, val imageHash: String, val videoHash: String, val episode: Int = 0)