package ir.kidzyland.story.util.extension

import android.content.Context
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.databinding.BindingAdapter
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.fanap.podchat.notification.GlideApp
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.HambazyApp
import ir.kidzyland.story.R
import ir.kidzygame.slider.ui.widget.RoundedCornersTransformations

enum class ImageSize { ACTUAL, LARGE, MEDIUM, SMALL }

fun getImageSizeBaseOnDensity(context: Context): ImageSize {
    val density: Float = context.resources.displayMetrics.density
    return if (BuildConfig.FLAVOR == "podbox") {
        ImageSize.ACTUAL
    } else if (density <= 1.5f) {
        ImageSize.MEDIUM
    } else if (density > 1.5f && density <= 2.0f) {
        ImageSize.MEDIUM
    } else if (density > 2.0f && density <= 3.0f) {
        ImageSize.LARGE
    } else {
        ImageSize.ACTUAL
    }
}

fun createImageUrlFromHash(imageHsh: String?): String {
    return BuildConfig.IMAGE_BASE_URL + imageHsh + "?size=${HambazyApp.imageSize}"
}

fun createFileUrlFromHash(hash: String?): String {
    return BuildConfig.FILE_BASE_URL + hash
}


fun ImageView.hasImage(): Boolean {
    return drawable != null
}

/**
 * Load image from url
 *
 * @param hash image hash string
 *
 */
fun ImageView.loadImage(hash: String?) {
    GlideApp
        .with(context)
        .load(createImageUrlFromHash(hash))
        .centerCrop()
        .into(this)

}

/**
 * Load image from url
 *
 * @param hash image hash string
 * @param cornerInPixel corner radius pixel size
 *
 */
fun ImageView.loadImageWithRoundedCorners(hash: String?, cornerInPixel: Int) {
    GlideApp
        .with(context)
        .load(createImageUrlFromHash(hash))
        .transforms(
            CenterCrop(),
            RoundedCornersTransformations(
                context,
                cornerInPixel,
                0,
                RoundedCornersTransformations.CornerType.ALL
            )
        )
        .placeholder(R.drawable.ic_image_placeholder)
        .into(this)

}

/**
 * Load circle image from url
 *
 * @param hash image hash string
 *
 */
fun ImageView.loadCircleImage(
    hash: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder
) {
    GlideApp
        .with(context)
        .load(createImageUrlFromHash(hash))
        .circleCrop()
        .placeholder(placeholder)
        .into(this)

}

/**
 * Load file as circle image from url
 *
 * @param hash image hash string
 *
 */
fun ImageView.loadFileAsCircleImage(
    hash: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder
) {
    GlideApp
        .with(context)
        .load(createFileUrlFromHash(hash))
        .circleCrop()
        .placeholder(placeholder)
        .into(this)

}

fun ImageView.loadAvatar(hash: String?) {
    this.loadCircleImage(hash = hash, placeholder = R.mipmap.ic_default_avatar)
}


/**
 * Load image as Adjustable image, set width MATCH_PARENT  and calculate image width base on its new height
 *
 * @param hash image hash string
 *
 */
fun ImageView.loadAdjustable(hash: String?, cornerInPixel: Int = 0) {
    GlideApp.with(context)
        .load(createImageUrlFromHash(hash))
        .transforms(
            FitCenter(),
            RoundedCornersTransformations(
                context,
                cornerInPixel,
                0,
                RoundedCornersTransformations.CornerType.ALL
            )
        )
        .into(this)
}

/**
 * Load gif as Adjustable gif, set width MATCH_PARENT  and calculate image width base on its new height
 *
 * @param hash image hash string
 *
 */
fun ImageView.loadAdjustableGif(hash: String?, cornerInPixel: Int = 0) {
    GlideApp.with(context)
        .asGif()
        .load(createFileUrlFromHash(hash))
        .transforms(
            FitCenter(),
            RoundedCornersTransformations(
                context,
                cornerInPixel,
                0,
                RoundedCornersTransformations.CornerType.ALL
            )
        )
        .into(this)
}

/**
 * Create a binding adapter to load image from xml
 * @param imageUrl url to load
 * @param circleCrop is circle image?
 * @param cornerRadius image corner radius, only works if its not circular!
 */

@BindingAdapter(
    "imageUrl",
    "circleCrop",
    "cornerRadius",
    requireAll = false
)
fun ImageView.bindImageUrl(
    imageUrl: String?,
    circleCrop: Boolean = false,
    cornerRadius: Float,
) {
    if (circleCrop) {
        loadCircleImage(imageUrl)
    } else {
        if (cornerRadius > 0) {
            loadImageWithRoundedCorners(imageUrl, cornerRadius.toInt())
        } else {
            loadImage(imageUrl)
        }
    }
}