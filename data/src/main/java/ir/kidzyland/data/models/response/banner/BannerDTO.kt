package ir.kidzyland.data.models.response.banner

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.Banner

data class BannerDTO(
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

internal fun BannerDTO.toDomain(): Banner {

    return Banner(
        postId = postId,
        entityId = entityId,
        description = description,
        file = file,
        fileType = fileType,
        image = image,
        link = androidLink,
        order = order,
        title = title,
        openWithWebView = openWithWebView,
    )
}
