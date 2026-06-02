package ir.kidzyland.story.slider.ui.adapter

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.cardview.widget.CardView
import androidx.viewpager.widget.PagerAdapter
import com.badoo.mobile.util.WeakHandler
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import ir.kidzyland.story.R
import ir.kidzyland.story.slider.model.Slide
import ir.kidzyland.story.slider.ui.Slider
import ir.kidzyland.story.slider.ui.Slider.LayOutType

class SliderAdapter(
    context: Context,
    items: List<Slide>,
    layoutType: LayOutType = LayOutType.SQUARE,
    itemClickListener: AdapterView.OnItemClickListener?,
) : PagerAdapter() {
    private val layoutInflater: LayoutInflater
    private var items: List<Slide> = ArrayList()
    private val handler = WeakHandler()
    private var requestImageCounter = 0
    private var cornerType: LayOutType = LayOutType.SQUARE

    private var itemClickListener: AdapterView.OnItemClickListener?

    override fun getCount(): Int {
        return items.size
    }

    override fun isViewFromObject(view: View, `object`: Any): Boolean {
        return view === `object`
    }

    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        val view =
            layoutInflater.inflate(
                if (cornerType == LayOutType.SQUARE) R.layout.row_slider
                else R.layout.row_slider_radius,
                container,
                false,
            )
        val sliderImage: ImageView = view.findViewById(R.id.sliderImage)
        loadImage(sliderImage, items[position].imageUrl)
        container.addView(view)

        val parent: View =
            when (cornerType) {
                LayOutType.SQUARE -> view.findViewById<RelativeLayout>(R.id.parent)
                else -> view.findViewById<CardView>(R.id.parent)
            }
        parent.setOnClickListener { itemClickListener?.onItemClick(null, null, position, 0) }
        return view
    }

    override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
        var `object`: Any? = `object`
        try {
            container.removeView(`object` as View?)
            `object` = null
        } catch (e: Exception) {
            Log.w(
                Slider.TAG,
                "destroyItem: failed to destroy item and clear it's used resources",
                e,
            )
        }
    }

    /** Display the gallery image into the image view provided. */
    private fun loadImage(imageView: ImageView, url: String) {
        if (!TextUtils.isEmpty(url)) {
            val radiusInPixel =
                imageView.context.resources.getDimensionPixelSize(R.dimen.image_corners)
            Glide.with(imageView.context)
                .load(url)
                .listener(
                    object : RequestListener<Drawable> {
                        override fun onLoadFailed(
                            e: GlideException?,
                            model: Any?,
                            target: Target<Drawable?>,
                            isFirstResource: Boolean,
                        ): Boolean {
                            if (requestImageCounter < 3) {
                                requestImageCounter += 1
                                val runnable = Runnable { loadImage(imageView, url) }
                                handler.postDelayed(runnable, 1)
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
                            requestImageCounter = 0
                            return false
                        }
                    }
                )
                .transform(MultiTransformation(CenterCrop(), RoundedCorners(radiusInPixel)))
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.ic_image_placeholder)
                .into(imageView)
        }
    }

    init {
        this.items = items
        this.cornerType = layoutType
        layoutInflater = LayoutInflater.from(context)
        this.itemClickListener = itemClickListener
    }
}
