package ir.kidzygame.slider.ui.adapter

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ImageView
import androidx.viewpager.widget.PagerAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import ir.kidzygame.slider.model.Slide
import ir.kidzygame.slider.ui.Slider
import ir.kidzygame.slider.ui.widget.RoundedCornersTransformations
import ir.kidzygame.sliderlibrary.R
import java.util.*

class SliderAdapter(
    context: Context,
    items: List<Slide>,
    itemClickListener: AdapterView.OnItemClickListener?
) : PagerAdapter() {
    private val layoutInflater: LayoutInflater
    private val itemClickListener: AdapterView.OnItemClickListener?
    private var items: List<Slide> = ArrayList()
    private var imageCorner = 0
    override fun getCount(): Int {
        return items.size
    }

    override fun isViewFromObject(view: View, `object`: Any): Boolean {
        return view === `object`
    }



    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        val view = layoutInflater.inflate(R.layout.row_slider, container, false)
        val sliderImage = view.findViewById(R.id.sliderImage) as ImageView
        loadImage(sliderImage, items[position].imageUrl)
        val parent = view.findViewById(R.id.parent) as View
        parent.setOnClickListener { itemClickListener?.onItemClick(null, null, position, 0) }
        container.addView(view)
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
                e
            )
        }
    }

    /**
     * Display the gallery image into the image view provided.
     */
    private fun loadImage(imageView: ImageView, url: String) {
        if (!TextUtils.isEmpty(url)) {
            Glide
                .with(imageView.context)
                .load(url)
                .thumbnail(0.1f)
      /*          .listener(object : RequestListener<Drawable>{
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable>?,
                        isFirstResource: Boolean
                    ): Boolean {
                        loadImage(imageView, url)
                        return true
                    }

                    override fun onResourceReady(
                        resource: Drawable?,
                        model: Any?,
                        target: Target<Drawable>?,
                        dataSource: DataSource?,
                        isFirstResource: Boolean
                    ): Boolean {
                        return false
                    }

                })*/
                .transforms(
                    RoundedCornersTransformations(
                        imageView.context,
                        imageCorner,
                        0,
                        RoundedCornersTransformations.CornerType.ALL
                    )
                )
                .placeholder(R.drawable.ic_image_placeholder)
                .into(imageView)
        }
    }

    /**
     * Display the giff into the image view provided.
     */
    private fun loadGif(imageView: ImageView, url: String) {
        if (!TextUtils.isEmpty(url)) {
            Glide
                .with(imageView.context)
                .asGif()
                .load(url)
                .transforms(
                    CenterCrop(),
                    RoundedCornersTransformations(
                        imageView.context,
                        imageCorner,
                        0,
                        RoundedCornersTransformations.CornerType.ALL
                    )
                )
                .placeholder(R.drawable.ic_image_placeholder)
                .into(imageView)
        }
    }

    init {
        this.items = items
        this.itemClickListener = itemClickListener
        layoutInflater = LayoutInflater.from(context)
        imageCorner = context.resources.getDimensionPixelSize(R.dimen.image_corners)
    }
}