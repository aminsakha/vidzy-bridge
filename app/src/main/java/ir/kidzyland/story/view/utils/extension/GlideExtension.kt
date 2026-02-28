package ir.kidzyland.story.view.utils.extension

import android.graphics.drawable.Drawable
import androidx.lifecycle.LifecycleCoroutineScope
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun RequestBuilder<Drawable>.topRounded(radiusInPixel: Int): RequestBuilder<Drawable> {
    val radius = radiusInPixel.toFloat()
    return transform(
        MultiTransformation(CenterCrop(), GranularRoundedCorners(radius, radius, 0f, 0f))
    )
}

fun RequestBuilder<Drawable>.rounded(radiusInPixel: Int): RequestBuilder<Drawable> {
    return transform(MultiTransformation(CenterCrop(), RoundedCorners(radiusInPixel)))
}

fun RequestBuilder<Drawable>.retryOnFailed(
    scope: LifecycleCoroutineScope?,
    delayMillis: Long = 1_000L,
    maxRetries: Int = 3,
    load: () -> Unit,
): RequestBuilder<Drawable> {
    var retryCount = 0
    val listener =
        listener(
            object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable?>,
                    isFirstResource: Boolean,
                ): Boolean {
                    if (retryCount++ < maxRetries) {
                        scope?.launch {
                            delay(delayMillis)
                            load()
                        }
                    }
                    return true
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable?>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean,
                ): Boolean {
                    return false
                }
            }
        )
    return listener
}
