package ir.vidzy.app.util.extension

import android.content.Context
import android.util.Log
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.GlideBuilder
import com.bumptech.glide.annotation.GlideModule
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.module.AppGlideModule
import com.bumptech.glide.request.transition.DrawableCrossFadeFactory
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.VidzyApp
import ir.vidzy.app.util.glide.RoundedCornersTransformations
import ir.vidzy.app.util.glide.RoundedCornersTransformations.CornerType


@GlideModule
class VidzyGlideModule : AppGlideModule() {
    override fun applyOptions(context: Context, builder: GlideBuilder) {
        builder.setLogLevel(Log.ERROR)
    }
}

enum class ImageSize { ACTUAL, LARGE, MEDIUM, SMALL }

fun getImageSizeBaseOnDensity(context: Context): ImageSize {
    val density: Float = context.resources.displayMetrics.density
    return if (BuildConfig.FLAVOR == "podbox") {
        ImageSize.ACTUAL
    } else if (density == 0.75f) {
        ImageSize.MEDIUM
    } else if (density >= 1.0f && density < 1.5f) {
        ImageSize.MEDIUM
    } else if (density == 1.5f) {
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
    return BuildConfig.IMAGE_BASE_URL + imageHsh
}

fun createFileUrlFromHash(fileHash: String?): String {
    return BuildConfig.VIDEO_BASE_URL + fileHash
}


/**
 * Load image from url
 *
 * @param hash image hash string
 *
 */
fun ImageView.loadImage(
    hash: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
) {
    Glide
        .with(context)
        .load(createImageUrlFromHash(hash))
        .centerCrop()
        .placeholder(placeholder)
        .into(this)

}


/**
 * Load gif from url
 *
 * @param hash gif hash string
 *
 */
fun ImageView.loadGif(hash: String?, cornerInPixel: Int) {
    Glide
        .with(context)
        .asGif()
        .load(createFileUrlFromHash(hash))
        .transform(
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
 * Load image from url
 *
 * @param hash image hash string
 * @param cornerInPixel corner radius pixel size
 *
 */
fun ImageView.loadImageWithRoundedCorners(
    hash: String?,
    cornerInPixel: Int,
    cornerType: CornerType = RoundedCornersTransformations.CornerType.ALL
) {
    Glide
        .with(context)
        .load(createImageUrlFromHash(hash))
        .transform(
            CenterCrop(),
            RoundedCornersTransformations(
                context,
                cornerInPixel,
                0,
                cornerType
            )
        )
        .placeholder(R.drawable.ic_video_placeholder)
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
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder_circle
) {
    Glide
        .with(context)
        .load(createImageUrlFromHash(hash))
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
    Glide.with(context)
        .load(createImageUrlFromHash(hash))
        .transform(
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
            loadImage(imageUrl, R.drawable.ic_video_placeholder)
        }
    }
}