package ir.kidzyland.story.view.utils.extension

import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target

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
    delayMillis: Long = 1000L,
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
                        Handler(Looper.getMainLooper()).postDelayed({ load() }, delayMillis)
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
