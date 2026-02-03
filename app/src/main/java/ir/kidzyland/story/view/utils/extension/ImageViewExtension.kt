package ir.kidzyland.story.view.utils.extension

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.animation.addListener
import androidx.core.graphics.drawable.toDrawable
import com.badoo.mobile.util.WeakHandler
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.request.transition.Transition
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.story.App
import ir.kidzyland.story.R
import ir.kidzyland.story.view.utils.glide.RoundedCornersTransformations
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class ImageSize { ACTUAL, LARGE, MEDIUM, SMALL }

fun getImageSizeBaseOnDensity(): ImageSize {
    return ImageSize.ACTUAL
}


fun createImageUrlFromHash(imageHsh: String?): String {
    return RuntimeConfig.env.imageBaseUrl + imageHsh + "?size = ${App.imageSize}"
}

fun createThumbNailUrlFromHashForDetails(imageHsh: String?): String {
    return RuntimeConfig.env.imageBaseUrl + imageHsh + "?size=LARGE"
}

suspend fun loadBitmap(
    context: Context,
    hash: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
): Bitmap = suspendCancellableCoroutine { cont ->
    val target = Glide.with(context)
        .asBitmap()
        .load(createImageUrlFromHash(hash))
        .centerCrop()
        .placeholder(placeholder)
        .into(object : CustomTarget<Bitmap>() {
            override fun onResourceReady(
                resource: Bitmap,
                transition: Transition<in Bitmap>?
            ) {
                if (cont.isActive) cont.resume(resource)
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                if (cont.isActive)
                    cont.resumeWithException(
                        IllegalStateException("Glide load failed")
                    )
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                // Called when cancelled
            }
        })

    cont.invokeOnCancellation {
        Glide.with(context).clear(target)
    }
}

// Function to smoothly change the image resource with animation
fun ImageView.animateImageChange(newImageRes: Int, duration: Long = 1000) {
    // Fade out
    ObjectAnimator.ofFloat(this, "alpha", 1f, 0f).apply {
        this.duration = duration / 2
        interpolator = DecelerateInterpolator()
        addListener(onEnd = {
            // Change the image resource
            this@animateImageChange.setImageResource(newImageRes)
            // Fade in
            ObjectAnimator.ofFloat(this@animateImageChange, "alpha", 0f, 1f).apply {
                this.duration = duration / 2
                interpolator = DecelerateInterpolator()
                start()
            }
        })
        start()
    }
}

// Extension function for fade-in animation
fun ImageView.fadeIn(duration: Long = 500) {
    this.apply {
        visibility = View.VISIBLE // Ensure the view is visible
        alpha = 0f // Start from fully transparent
        ObjectAnimator.ofFloat(this, "alpha", 1f).apply {
            this.duration = duration
            start()
        }
    }
}

// Function to animate the "sun" movement and scaling
fun ImageView.animateSun(rising: Boolean, duration: Long = 1000) {
    val startScale = if (rising) 0.5f else 1f
    val endScale = if (rising) 1f else 0.5f
    val startAlpha = if (rising) 0.5f else 1f
    val endAlpha = if (rising) 1f else 0.5f

    // Scale and alpha animation for the sun
    ValueAnimator.ofFloat(0f, 1f).apply {
        this.duration = duration
        interpolator = AccelerateDecelerateInterpolator()
        addUpdateListener { animation ->
            val progress = animation.animatedValue as Float
            val mScale = startScale + (endScale - startScale) * progress
            val mAlpha = startAlpha + (endAlpha - startAlpha) * progress
            scaleX = mScale
            scaleY = mScale
            alpha = mAlpha
        }
        start()
    }
}


fun ImageView.loadStoryImage(
    imageUrl: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder

) {
    if (!TextUtils.isEmpty(imageUrl)) {
        val handler = WeakHandler()
        Glide
            .with(context)
            .load(imageUrl)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable?>,
                    isFirstResource: Boolean
                ): Boolean {
                    // crash on stories with no image when activity destroy
                    val runnable = Runnable { loadStoryImage(imageUrl) }
                    handler.postDelayed(runnable, 1)
                    return true
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable?>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }

            })
            .placeholder(placeholder)
            .into(this)
    }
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
    imageUrl: String?,
    cornerInPixel: Int,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder_small
) {
    if (!TextUtils.isEmpty(imageUrl)) {
        val handler = WeakHandler()
        Glide
            .with(context)
            .load(imageUrl)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable?>,
                    isFirstResource: Boolean
                ): Boolean {
                    val runnable = Runnable {
                        loadImageWithRoundedCornersLarge(imageUrl, cornerInPixel)
                    }
                    handler.postDelayed(runnable, 1)
                    return true
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable?>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }

            })
            .transforms(
                CenterCrop(),
                RoundedCornersTransformations(
                    context,
                    cornerInPixel,
                    0,
                    RoundedCornersTransformations.CornerType.ALL
                )
            ).transition(DrawableTransitionOptions.withCrossFade())
            .placeholder(placeholder)
            .into(this)
    }

}

fun ImageView.loadImageWithRoundedCornersLargeForList(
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
        ).transition(DrawableTransitionOptions.withCrossFade())
        .placeholder(placeholder)
        .into(this)

}

fun ImageView.loadImageWithRoundedCornersLargeForSearch(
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
                RoundedCornersTransformations.CornerType.TOP
            )
        )
        .transition(DrawableTransitionOptions.withCrossFade())
        .placeholder(Color.TRANSPARENT.toDrawable())
        .error(placeholder)
        .fallback(placeholder)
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
    //todo we should care about if the image is http or not
    Glide
        .with(context)
        .load(hash)
        .circleCrop()
        .placeholder(placeholder)
        .into(this)

}

fun ImageView.loadAvatar(hash: String?) {
    this.loadCircleImage(hash = hash, placeholder = R.drawable.ic_placeholder_avatar)
}
