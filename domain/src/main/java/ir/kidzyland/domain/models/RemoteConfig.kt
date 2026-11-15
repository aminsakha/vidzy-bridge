package ir.kidzyland.domain.models

data class RemoteConfig(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String,
    val userChangedSliderTimerCount: Int?,
    val challengeEnable: Boolean = true,
    val loginEnable: Boolean = true,
    val appAccessEnable: Boolean = true,
    val interactiveStoriesEnable: Boolean = true,
)
