package ir.kidzyland.data.models.response

import com.google.gson.annotations.SerializedName

data class BannerItem(
    val entityId: Int,
    @SerializedName("open-with-webview")
    val openWithWebView: Boolean,
    val postId: Int,
    val name: String,
    val description: String,
    val title: String,
    val image: String,
    val order: String,
    val fileType: String,
    val file: String,
    @SerializedName("android-link")
    val androidLink: String
)

