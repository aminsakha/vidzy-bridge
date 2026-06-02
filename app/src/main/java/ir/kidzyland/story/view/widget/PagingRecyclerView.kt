package ir.kidzyland.story.view.widget

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.view.adapter.basaAdapter.BasePagingAdapter

class PagingRecyclerView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    RecyclerView(context, attrs) {

    private var skeletonEnableXml: Boolean = false
        set(value) {
            field = value
        }
        get() = field

    init {
        initAttributes(attrs)
    }

    @SuppressLint("Recycle", "CustomViewStyleable")
    private fun initAttributes(attrs: AttributeSet?) {

        context.theme.obtainStyledAttributes(attrs, R.styleable.PagingRecyclerView, 0, 0).apply {
            attrs?.let {
                val typedArray =
                    context.obtainStyledAttributes(it, R.styleable.PagingRecyclerView, 0, 0)

                skeletonEnableXml =
                    typedArray.getBoolean(
                        R.styleable.PagingRecyclerView_prv_disableSkeletonLoading,
                        false,
                    )

                typedArray.recycle()
            }
        }
    }

    /** set adapter */
    fun setAdapter(adapter: BasePagingAdapter<*, *>): PagingRecyclerView {
        this.adapter = adapter.apply { if (skeletonEnableXml) disableSkeletonLoading() }
        return this
    }

    /** set layout manager */
    fun setLayoutManager(layoutManager: LayoutManager): PagingRecyclerView {
        this.layoutManager = layoutManager
        return this
    }
}
