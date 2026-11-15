package ir.kidzyland.domain.models

import java.net.URI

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
) {
    fun updateUrl(flavor: String): String? {
        if (!isUpdateReady && !isForceUpdate) return null

        return when (flavor) {
            "bazaar" -> "bazaar://details?id=ir.kidzyland.story"
            "myket" -> "myket://check-update?id=ir.kidzyland.story"
            "direct" -> {
                val directUrl = link.trim()
                val uri = runCatching { URI(directUrl) }.getOrNull() ?: return null
                if (uri.host == null || uri.rawUserInfo != null ||
                    uri.scheme?.lowercase() !in listOf("http", "https")
                ) return null
                directUrl
            }
            else -> null
        }
    }
}
