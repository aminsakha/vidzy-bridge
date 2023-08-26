package ir.kidzygame.slider.ui

import android.content.Context
import android.util.AttributeSet
import android.util.Log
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
import ir.kidzygame.sliderlibrary.R
import java.util.*

class Slider : RelativeLayout, OnPageChangeListener, Runnable {
    private lateinit var viewPager: LooperWrapViewPager
    private lateinit var onViewPagerClicked: () -> Unit
    private var itemClickListener: AdapterView.OnItemClickListener? = null
    private lateinit var onPageChanged: () -> Unit

    //Custom attributes
    private var mustLoopSlides = true
    private var slideShowInterval = 1000L

    private var slideCount = 0
    private var currentPageNumber = 0

    private var sliderItemsStartTimes: List<Int>? = null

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
                mustLoopSlides = typedArray.getBoolean(R.styleable.BannerSlider_loopSlides, false)
                val slideShowIntervalSecond =
                    typedArray.getInt(R.styleable.BannerSlider_intervalSecond, 100000)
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

        viewPager.id = viewPagerId

        val pagerMargin = resources.getDimensionPixelSize(R.dimen.pager_margin)
        val viewPagerParams =
            LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        viewPagerParams.addRule(ABOVE)

        viewPager.layoutParams = viewPagerParams
        viewPager.addOnPageChangeListener(this@Slider)
        viewPager.clipChildren = false
        viewPager.clipToPadding = false
        viewPager.pageMargin = pagerMargin
        viewPager.overScrollMode = 2
        val sidePadding = resources.getDimensionPixelSize(R.dimen.side_padding)
        viewPager.setPadding(sidePadding, 0, sidePadding, 0)
        viewPager.offscreenPageLimit = 2

        //TODO DOUBLE CODE
        viewPager.removeAllViews()
        // Set transformer
        viewPager.setPageTransformer(false, CarouselEffectTransformer(viewPager.context))
        addView(viewPager)
        val adapter = SliderAdapter(context, slideList, itemClickListener)
        viewPager.adapter = adapter
        slideCount = slideList.size
        viewPager.currentItem = 0
        viewPager.setOnClickListener {
            onViewPagerClicked()
        }

        if (slideCount > 1) setupTimer()
    }

    override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}
    override fun onPageSelected(position: Int) {
        currentPageNumber = position
        onPageChanged()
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
//        slideToNextPage()
    }

    // setters
    fun setItemClickListener(itemClickListener: AdapterView.OnItemClickListener?) {
        this.itemClickListener = itemClickListener
    }

    fun setOnPageChanged(onPageChanged: () -> Unit) {
        this.onPageChanged = onPageChanged
    }

    fun setOnViewPagerClicked(onViewPagerClicked: () -> Unit) {
        this.onViewPagerClicked = onViewPagerClicked
    }

    fun slideToPrevPage() {
        try {
            if (currentPageNumber > 1)
                currentPageNumber -= 1
            else
                currentPageNumber = slideCount
            viewPager.setCurrentItem(currentPageNumber - 1, true)
            handler.removeCallbacksAndMessages(null)
        } catch (e: Exception) {
        }
    }

    fun slideToNextPage() {
        try {
            if (currentPageNumber < slideCount)
                currentPageNumber += 1
            else
                currentPageNumber = 1
            viewPager.setCurrentItem(currentPageNumber, true)
            handler.removeCallbacksAndMessages(null)
        } catch (e: Exception) {
        }
    }

    fun slide(pageNumber: Int) {
        Log.d("BeeB", "slide to  $pageNumber")

        try {
//            if (currentPageNumber < slideCount)
//                currentPageNumber += 1
//            else
//                currentPageNumber = 1
            viewPager.setCurrentItem(pageNumber, true)
            handler.removeCallbacksAndMessages(null)
        } catch (e: Exception) {
        }
    }

    private fun generateId(): Int {
        return Math.abs(Random().nextInt(5000 - 1000 + 1) + 1000)
    }

    fun addAllSlidesStartTimes(startSeconds: List<Int>) {
        this.sliderItemsStartTimes = startSeconds
    }

    fun updateSliderItem(playerCurrentPosition: Int) {
        sliderItemsStartTimes?.let {
            if (sliderItemsStartTimes!!.size > 1) {

                var slideNum = 0

                sliderItemsStartTimes!!.forEachIndexed { index, time ->

                    Log.d(
                        "Bee",
                        "current time Is : $playerCurrentPosition, itemStartTimeIs : $time"
                    )
                    if (playerCurrentPosition > time) {

                        slideNum = index
                        Log.d("Bee", "slide num increased to $slideNum")

                        if (sliderItemsStartTimes!!.size - 1 == index && currentPageNumber != slideNum) {

                            slide(slideNum)
                        }

                    } else {
                        Log.d(
                            "BeeB",
                            "current time Is : $playerCurrentPosition, itemStartTimeIs : $time"
                        )
                        Log.d(
                            "BeeB",
                            "slide num increased to $slideNum , current page num is $currentPageNumber"
                        )
                        if (currentPageNumber != slideNum)
                            slide(slideNum)
                    }
                }
            }
        }
    }

    companion object {
        const val TAG = "SLIDER"
    }
}