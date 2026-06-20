package ir.vidzy.tv.common.model

data class RemoteConfigInfoModel(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String,
)
