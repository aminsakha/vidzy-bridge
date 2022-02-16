package ir.kidzygame.slider.ui

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.RelativeLayout
import androidx.annotation.AttrRes
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import ir.kidzygame.slider.model.Slide
import ir.kidzygame.slider.ui.adapter.SliderAdapter
import ir.kidzygame.slider.ui.widget.CarouselEffectTransformer
import ir.kidzygame.slider.ui.widget.LooperWrapViewPager
import ir.kidzygame.slider.ui.widget.SlideIndicatorsGroup
import ir.kidzygame.sliderlibrary.R
import java.util.*

class Slider : RelativeLayout, OnPageChangeListener, Runnable {
    private lateinit var viewPager: LooperWrapViewPager
    private var itemClickListener: AdapterView.OnItemClickListener? = null

    //Custom attributes
    private var indicatorSize = 0
    private var mustAnimateIndicators = false
    private var mustLoopSlides = false
    private var slideIndicatorsGroup: SlideIndicatorsGroup? = null
    private var slideShowInterval = 5000L

    private var slideCount = 0
    private var currentPageNumber = 0
    private var hideIndicators = false

    constructor(context: Context) : super(context) {}
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        parseCustomAttributes(attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, @AttrRes defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        parseCustomAttributes(attrs)
    }

    private fun parseCustomAttributes(attributeSet: AttributeSet?) {
        if (attributeSet != null) {
            val typedArray = context.obtainStyledAttributes(attributeSet, R.styleable.BannerSlider)
            try {
                indicatorSize = typedArray.getDimensionPixelSize(
                    R.styleable.BannerSlider_indicatorSize,
                    resources.getDimensionPixelSize(R.dimen.default_indicator_size)
                )
                mustAnimateIndicators =
                    typedArray.getBoolean(R.styleable.BannerSlider_animateIndicators, true)
                mustLoopSlides = typedArray.getBoolean(R.styleable.BannerSlider_loopSlides, false)
                hideIndicators =
                    typedArray.getBoolean(R.styleable.BannerSlider_hideIndicators, false)
                val slideShowIntervalSecond =
                    typedArray.getInt(R.styleable.BannerSlider_intervalSecond, 5)
                slideShowInterval = slideShowIntervalSecond * 1000L
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                typedArray.recycle()
            }
        }
        gravity = Gravity.CENTER
    }

    fun addSlides(slideList: List<Slide>) {
        if (slideList.isEmpty()) return
        viewPager = LooperWrapViewPager(context)

        val viewPagerId = generateId()
        val indicatorId = generateId()

        viewPager.id = viewPagerId

        val pagerMargin = resources.getDimensionPixelSize(R.dimen.pager_margin)
        val viewPagerParams =
            LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        viewPagerParams.addRule(ABOVE, indicatorId)

        viewPager.layoutParams = viewPagerParams
        viewPager.addOnPageChangeListener(this@Slider)
        viewPager.clipChildren = false
        viewPager.clipToPadding = false
        viewPager.pageMargin = pagerMargin
        viewPager.overScrollMode = 2
        val sidePadding = resources.getDimensionPixelSize(R.dimen.side_padding)
        viewPager.setPadding(sidePadding, 0, sidePadding, 0)
        viewPager.offscreenPageLimit = slideList.size + 2
        // Set transformer
        viewPager.setPageTransformer(false, CarouselEffectTransformer(viewPager.context))
        addView(viewPager)
        val adapter = SliderAdapter(context, slideList) { adapterView, view, position, l ->
            itemClickListener?.let {
                it.onItemClick(adapterView, view, position, l)
            }
        }
        viewPager.adapter = adapter
        slideCount = slideList.size
        viewPager.currentItem = slideCount - 1


        if (!hideIndicators && slideCount > 1) {
            slideIndicatorsGroup = SlideIndicatorsGroup(
                context,
                indicatorSize,
                mustAnimateIndicators
            ).apply {
                id = indicatorId
                setSlides(slideCount)
                onSlideChange(slideCount - 1)
            }

            addView(slideIndicatorsGroup)
        }
        if (slideCount > 1) setupTimer()
    }

    override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}
    override fun onPageSelected(position: Int) {
        currentPageNumber = position
        slideIndicatorsGroup?.let {
            if (hideIndicators)
                return

            when (position) {
                0 -> it.onSlideChange(slideCount - 1)
                slideCount + 1 -> it.onSlideChange(0)
                else -> it.onSlideChange(position - 1)
            }
        }
    }

    override fun onPageScrollStateChanged(state: Int) {
        when (state) {
            ViewPager.SCROLL_STATE_DRAGGING -> {
                handler.removeCallbacks(this)
                handler.removeCallbacksAndMessages(null)
            }
            ViewPager.SCROLL_STATE_IDLE -> setupTimer()
        }
    }

    fun getCurrentPosition(): Int = currentPageNumber

    private fun setupTimer() {
        try {
            if (mustLoopSlides) {
                handler.postDelayed(this, slideShowInterval)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun run() {
        try {
            if (currentPageNumber < slideCount) currentPageNumber += 1 else currentPageNumber =
                1
            viewPager.setCurrentItem(currentPageNumber - 1, true)
            handler.removeCallbacksAndMessages(null)
        } catch (e: Exception) {
        }
    }

    // setters
    fun setItemClickListener(itemClickListener: AdapterView.OnItemClickListener?) {
        this.itemClickListener = itemClickListener
    }

    fun slideToNextPage() {
        try {
            if (currentPageNumber < slideCount) currentPageNumber += 1 else currentPageNumber =
                1
            viewPager.setCurrentItem(currentPageNumber - 1, true)
            handler.removeCallbacksAndMessages(null)
            //handler.postDelayed(this, slideShowInterval)
        } catch (e: Exception) {
        }    }

    fun slideToPrevPage(){
        try {
            if (currentPageNumber > 1) currentPageNumber -= 1 else currentPageNumber =
                1
            viewPager.setCurrentItem(currentPageNumber - 1, true)
            handler.removeCallbacksAndMessages(null)
            //handler.postDelayed(this, slideShowInterval)
        } catch (e: Exception) {
        }
    }

    fun setHideIndicators(hideIndicators: Boolean) {
        this.hideIndicators = hideIndicators
        try {
            if (hideIndicators) slideIndicatorsGroup!!.visibility =
                INVISIBLE else slideIndicatorsGroup!!.visibility = VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun generateId(): Int {
        return Math.abs(Random().nextInt(5000 - 1000 + 1) + 1000)
    }

    companion object {
        const val TAG = "SLIDER"
    }
}