package ir.vidzy.domain.model

data class RemoteConfigInfo(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String?,
    val needForceLogout: Boolean = false,
    val appAccessEnabled: Boolean = true,
    val loginEnabled: Boolean = true,
    val challengeEnabled: Boolean = true,
    val subscriptionEnabled: Boolean = true,
)
