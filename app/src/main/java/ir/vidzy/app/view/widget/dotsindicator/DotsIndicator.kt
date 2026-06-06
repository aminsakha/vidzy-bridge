package ir.vidzy.app.view.widget.dotsindicator

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.annotation.DrawableRes
import ir.vidzy.app.R

class DotsIndicator : LinearLayout {

    var selection: Int = 0
        private set

    private var dotsCount: Int = 2
    private var dotHeight: Int = Utils.dpToPx(8)
    private var dotWidth: Int = Utils.dpToPx(8)
    var firstDotHeight: Int = Utils.dpToPx(8)
    var firstDotWidth: Int = Utils.dpToPx(8)
    var marginsBetweenDots: Int = Utils.dpToPx(15)
    var marginsVerticalDots: Int = Utils.dpToPx(5)
    var selectedDotScaleFactor: Float = 1.1f
    private var selectedDotResource: Int = R.drawable.circle_selected
    private var unselectedDotResource: Int = R.drawable.circle_unselected

    var onSelectListener: ((position: Int) -> Unit)? = null

    constructor(context: Context?) : super(context) {
        orientation = HORIZONTAL
        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        gravity = Gravity.CENTER
    }

    constructor(context: Context?, attrs: AttributeSet) : super(context, attrs) {
        orientation = HORIZONTAL
        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        gravity = Gravity.CENTER

        val ta = getContext().obtainStyledAttributes(attrs, R.styleable.DotsIndicator, 0, 0)
        dotsCount = ta.getInt(R.styleable.DotsIndicator_dots_count, 3)

        selectedDotScaleFactor =
            ta.getFloat(R.styleable.DotsIndicator_selected_dot_scale_factor, 1.4f)

        selectedDotResource =
            ta.getResourceId(R.styleable.DotsIndicator_selected_dot_resource, selectedDotResource)

        unselectedDotResource =
            ta.getResourceId(
                R.styleable.DotsIndicator_unselected_dot_resource,
                unselectedDotResource,
            )

        dotHeight = ta.getDimensionPixelSize(R.styleable.DotsIndicator_dot_height, dotHeight)

        dotWidth = ta.getDimensionPixelSize(R.styleable.DotsIndicator_dot_width, dotWidth)

        firstDotHeight =
            ta.getDimensionPixelSize(R.styleable.DotsIndicator_first_dot_height, firstDotHeight)

        firstDotWidth =
            ta.getDimensionPixelSize(R.styleable.DotsIndicator_first_dot_width, firstDotWidth)

        marginsBetweenDots =
            ta.getDimensionPixelSize(
                R.styleable.DotsIndicator_margins_between_dots,
                marginsBetweenDots,
            )

        initDots(dotsCount)
        ta.recycle()
    }

    fun initDots(dotsCount: Int) {
        removeAllViews()
        for (i: Int in 0 until dotsCount) {
            val dot = ImageView(context)
            dot.id = i
            dot.tag = i
            if (i == 0) {
                dot.layoutParams =
                    LayoutParams(firstDotHeight, firstDotWidth).apply {
                        this.setMargins(
                            marginsBetweenDots,
                            marginsVerticalDots,
                            marginsBetweenDots,
                            marginsVerticalDots,
                        )
                        this.gravity = Gravity.CENTER_VERTICAL
                    }
            } else {
                dot.layoutParams =
                    LayoutParams(dotHeight, dotWidth).apply {
                        this.marginEnd = marginsBetweenDots
                        this.gravity = Gravity.CENTER_VERTICAL
                    }
            }

            dot.scaleType = ImageView.ScaleType.FIT_XY

            if (selection == i) {
                dot.setImageResource(selectedDotResource)
            } else {
                dot.setImageResource(unselectedDotResource)
            }

            if (selection == i) {
                dot.scaleX = selectedDotScaleFactor
                dot.scaleY = selectedDotScaleFactor
            }

            dot.setOnClickListener {
                onSelectListener?.invoke(it.tag as Int)
                setDotSelection(it.tag as Int)
            }
            addView(dot)
        }
        setDotSelection(selection)
    }

    fun setDotSelection(position: Int) {
        if (position == selection) return
        val newSelection: ImageView = findViewById(position)
        val selectedDot: ImageView = findViewWithTag(selection)

        val increaseAnimator = ValueAnimator.ofFloat(1f, selectedDotScaleFactor)
        val decreaseAnimator = ValueAnimator.ofFloat(selectedDotScaleFactor, 1f)

        increaseAnimator.addUpdateListener { animator ->
            val value: Float = animator.animatedValue as Float
            newSelection.scaleX = value
            newSelection.scaleY = value
        }

        decreaseAnimator.addUpdateListener {
            val value: Float = it.animatedValue as Float
            selectedDot.scaleX = value
            selectedDot.scaleY = value
        }

        increaseAnimator.start()
        decreaseAnimator.start()

        val animationListener =
            object : Animator.AnimatorListener {
                override fun onAnimationRepeat(animation: Animator) {}

                override fun onAnimationEnd(animation: Animator) {
                    newSelection.scaleX = selectedDotScaleFactor
                    newSelection.scaleY = selectedDotScaleFactor

                    selectedDot.scaleX = 1f
                    selectedDot.scaleY = 1f
                }

                override fun onAnimationCancel(animation: Animator) {}

                override fun onAnimationStart(animation: Animator) {}
            }

        increaseAnimator.addListener(animationListener)
        decreaseAnimator.addListener(animationListener)

        newSelection.setImageResource(selectedDotResource)
        selectedDot.setImageResource(unselectedDotResource)
        selection = newSelection.tag as Int
    }

    fun setDotsDrawable(
        @DrawableRes selectedDot: Int = R.drawable.circle_selected,
        @DrawableRes unselectedDot: Int = R.drawable.circle_unselected,
    ) {
        selectedDotResource = selectedDot
        unselectedDotResource = unselectedDot
    }

    /** Usage */

    /**
     * ***XML*** <com.mazenrashed.dotsindicator.DotsIndicator android:id="@+id/dots_indicator"
     * android:layout_width="wrap_content" android:layout_height="wrap_content" app:dots_count="4"
     * />
     *
     * <com.mazenrashed.dotsindicator.DotsIndicator android:id="@+id/dots_indicator"
     * android:layout_width="wrap_content" android:layout_height="wrap_content" app:dot_height="7dp"
     * app:dot_width="7dp" app:dots_count="4" app:first_dot_height="14dp" app:first_dot_width="14dp"
     * app:selected_dot_resource="@drawable/circle_white"
     * app:unselected_dot_resource="@drawable/circle_gray" app:margins_between_dots="17dp"
     * app:selected_dot_scale_factor="1.4" />
     *
     * **KOTLIN***
     *
     * // Set selection dotsIndicator.setDotSelection(position)
     *
     * // Set or change dots count dotsIndicator.initDots(dotsCount)
     *
     * // Select listener dotsIndicator.onSelectListener = { Toast.makeText(this, "page $it
     * selected", Toast.LENGTH_SHORT).show() }
     */
}
