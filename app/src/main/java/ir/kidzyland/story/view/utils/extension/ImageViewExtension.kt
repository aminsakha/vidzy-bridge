package ir.kidzyland.story.view.utils.extension

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.Log
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.animation.addListener
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.story.R
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

// Function to smoothly change the image resource with animation
fun ImageView.animateImageChange(newImageRes: Int, duration: Long = 1000) {
    // Fade out
    ObjectAnimator.ofFloat(this, "alpha", 1f, 0f).apply {
        this.duration = duration / 2
        interpolator = DecelerateInterpolator()
        addListener(
            onEnd = {
                // Change the image resource
                this@animateImageChange.setImageResource(newImageRes)
                // Fade in
                ObjectAnimator.ofFloat(this@animateImageChange, "alpha", 0f, 1f).apply {
                    this.duration = duration / 2
                    interpolator = DecelerateInterpolator()
                    start()
                }
            }
        )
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

private fun ImageView.createGlideBuilder(
    imageUrl: String?,
    placeholder: Int,
): RequestBuilder<Drawable> =
    Glide.with(context)
        .load(imageUrl)
        .placeholder(placeholder)
        .transition(DrawableTransitionOptions.withCrossFade())

fun ImageView.loadImageWithRetry(
    imageUrl: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
) {
    if (imageUrl.isNullOrBlank()) return
    val scope = findViewTreeLifecycleOwner()?.lifecycleScope
    createGlideBuilder(imageUrl, placeholder)
        .retryOnFailed(scope = scope) { loadImageWithRetry(imageUrl, placeholder) }
        .into(this)
}

fun ImageView.loadRoundedImage(
    imageUrl: String?,
    cornerInPixel: Int,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
) {
    createGlideBuilder(imageUrl, placeholder).rounded(cornerInPixel).into(this)
}

fun ImageView.loadRoundedImageWithRetry(
    imageUrl: String?,
    cornerInPixel: Int,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
) {
    if (imageUrl.isNullOrBlank()) return
    val scope = findViewTreeLifecycleOwner()?.lifecycleScope
    createGlideBuilder(imageUrl, placeholder)
        .retryOnFailed(scope = scope) {
            loadRoundedImageWithRetry(imageUrl, cornerInPixel, placeholder)
        }
        .rounded(cornerInPixel)
        .into(this@loadRoundedImageWithRetry)
}

fun ImageView.loadTopRoundedImage(
    imageUrl: String?,
    cornerInPixel: Int,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
) {
    if (imageUrl.isNullOrBlank()) return

    createGlideBuilder(imageUrl, placeholder)
        .placeholder(Color.TRANSPARENT.toDrawable())
        .topRounded(cornerInPixel)
        .error(placeholder)
        .fallback(placeholder)
        .into(this)
}

fun ImageView.loadAvatarImage(imageUrl: String?) {
    Log.d("HomeAvatar", "avatar=$imageUrl")
    val placeholder = R.drawable.ic_placeholder_avatar
    val normalizedImageUrl = imageUrl
    if (normalizedImageUrl == null) {
        Glide.with(context).clear(this)
        setImageResource(placeholder)
        return
    }

    createGlideBuilder(normalizedImageUrl, placeholder)
        .placeholder(placeholder)
        .error(placeholder)
        .fallback(placeholder)
        .circleCrop()
        .into(this)
}

fun ImageView.loadCircleImage(
    imageUrl: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
) {
    createGlideBuilder(imageUrl, placeholder).placeholder(placeholder).circleCrop().into(this)
}

suspend fun loadBitmap(
    context: Context,
    imageUrl: String?,
    @DrawableRes placeholder: Int = R.drawable.ic_image_placeholder,
): Bitmap = suspendCancellableCoroutine { cont ->
    if (imageUrl.isNullOrBlank()) {
        cont.resumeWithException(IllegalArgumentException("Image URL is null or blank"))
        return@suspendCancellableCoroutine
    }
    val glide = Glide.with(context.applicationContext)

    val target =
        glide
            .asBitmap()
            .load(imageUrl)
            .centerCrop()
            .placeholder(placeholder)
            .into(
                object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: Transition<in Bitmap>?,
                    ) {
                        if (cont.isActive) cont.resume(resource)
                    }

                    override fun onLoadFailed(errorDrawable: Drawable?) {
                        if (cont.isActive)
                            cont.resumeWithException(
                                Exception("Glide failed to load image: $imageUrl")
                            )
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {
                        // No-op: handled by invokeOnCancellation
                    }
                }
            )

    cont.invokeOnCancellation { glide.clear(target) }
}

fun createImageUrlFromHash(imageHash: String?): String {
    return "${RuntimeConfig.env.imageBaseUrl}$imageHash"
}

//private fun normalizeAvatarImageUrl(imageUrl: String?): String? {
//    val trimmedImageUrl = imageUrl?.trim()?.takeIf { it.isNotBlank() } ?: return null
//    if (trimmedImageUrl.any { it.isWhitespace() }) return null
//
//    val uri = Uri.parse(trimmedImageUrl)
//    return when (uri.scheme?.lowercase()) {
//        "http", "https" -> trimmedImageUrl.takeIf { uri.host.isNullOrBlank().not() }
//        null -> {
//            val baseUrl = RuntimeConfig.env.imageBaseUrl.trimEnd('/')
//            val imagePath = trimmedImageUrl.trimStart('/')
//            "$baseUrl/$imagePath"
//        }
//        else -> null
//    }
//}
