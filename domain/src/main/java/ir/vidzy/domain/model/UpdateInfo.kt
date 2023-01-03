package ir.vidzy.domain.model

data class UpdateInfo(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String?,
    val needForceLogout: Boolean = false
)