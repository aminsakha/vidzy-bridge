package ir.kidzyland.story.playback.ui.activity

sealed interface StoryPlaybackState {
    data object Idle : StoryPlaybackState

    data object Playing : StoryPlaybackState

    data object Suggestions : StoryPlaybackState

    data object Info : StoryPlaybackState

    data object Sentence : StoryPlaybackState
}
