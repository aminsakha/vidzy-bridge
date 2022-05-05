package ir.kidzyland.story.view.utils.extension

import android.content.Context
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import ir.kidzyland.story.App
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.view.utils.glide.RoundedCornersTransformations

enum class ImageSize { ACTUAL, LARGE, MEDIUM, SMALL }

fun getImageSizeBaseOnDensity(context: Context): ImageSize {
    return ImageSize.ACTUAL
    /* val density: Float = context.resources.displayMetrics.density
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
     }*/
}


fun createImageUrlFromHash(imageHsh: String?): String {
    return BuildConfig.IMAGE_BASE_URL + imageHsh + "?size = ${App.imageSize}"
}

fun createThumbNailUrlFromHashForDetails(imageHsh: String?): String {
    return BuildConfig.IMAGE_BASE_URL + imageHsh + "?size=LARGE"
}


fun createThumbNailUrlFromHash(imageHsh: String?): String {
    return BuildConfig.IMAGE_BASE_URL + imageHsh + "?size=MEDIUM"
}


/**
 * Load image from url
 *
 * @param hash image hash string
 *
 */
fun ImageView.loadImage(hash: String?) {
    Glide
        .with(context)
        .load(createImageUrlFromHash(hash))
        .centerCrop()
        //.placeholder(R.drawable.ic_story_placeholder)
        .into(this)

}

fun ImageView.loadStoryImage(
    hash: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder

) {
    Glide
        .with(context)
        .load(createImageUrlFromHash(hash))
        .placeholder(placeholder)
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
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder
) {
    Glide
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
        .placeholder(placeholder)
        .into(this)

}

fun ImageView.loadImageWithRoundedCornersLarge(
    hash: String?,
    cornerInPixel: Int,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder
) {
    Glide
        .with(context)
        .load(createThumbNailUrlFromHashForDetails(hash))
        .transforms(
            CenterCrop(),
            RoundedCornersTransformations(
                context,
                cornerInPixel,
                0,
                RoundedCornersTransformations.CornerType.ALL
            )
        )
        .placeholder(placeholder)
        .into(this)

}

fun ImageView.loadThumbNailWithRoundedCorners(hash: String?, cornerInPixel: Int) {
    Glide
        .with(context)
        .load(createThumbNailUrlFromHash(hash))
        .transforms(
            CenterCrop(),
            RoundedCornersTransformations(
                context,
                cornerInPixel,
                0,
                RoundedCornersTransformations.CornerType.ALL
            )
        )
        //.placeholder(R.drawable.ic_story_placeholder)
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
    Glide
        .with(context)
        .load(createImageUrlFromHash(hash))
        .circleCrop()
        .placeholder(placeholder)
        .into(this)

}

fun ImageView.loadAvatar(hash: String?) {
    this.loadCircleImage(hash = hash, placeholder = R.drawable.ic_placeholder_avatar)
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