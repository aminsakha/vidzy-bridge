package ir.vidzy.domain.model

enum class ClientMessageType(val value: String) {
    AppCrash("app_crash"),
    TvCrash("tv_crash"),
    PlaybackError("playback_error"),
    PlaybackStats("playback_stats"),
}
