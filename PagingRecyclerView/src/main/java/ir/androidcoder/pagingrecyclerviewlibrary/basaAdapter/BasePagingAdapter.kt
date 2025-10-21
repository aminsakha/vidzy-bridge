package ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter

import android.util.TypedValue
import androidx.annotation.DimenRes
import androidx.annotation.LayoutRes
import androidx.lifecycle.MutableLiveData
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import koleton.api.hideSkeleton
import koleton.api.loadSkeleton

/**
 * BasePagingAdapter is a customizable PagingDataAdapter designed to work with PagingRecyclerView.
 *
 * Key Features:
 * - Automatically manages shimmer loading (skeleton) views during initial and paginated loading.
 * - Exposes LiveData (`newPageLoading`) to notify UI about the state of paginated loading.
 * - Allows optional customization of shimmer spacing and corner radius via `customShimmer`.
 * - Enables external handling of Paging LoadStates through `loadStateListener`.
 *
 * This abstract class simplifies shimmer integration and loading state handling for paged lists.
 *
 * @param T The type of items in the list.
 * @param VH The type of ViewHolder used.
 * @param diffCallback Callback for calculating the diff between two non-null items.
 * @param recyclerView The custom PagingRecyclerView instance to apply shimmer and control loading state UI.
 * @param layout The layout resource used for shimmer skeletons.
 */
abstract class BasePagingAdapter<T : Any, VH : RecyclerView.ViewHolder>(
    diffCallback: DiffUtil.ItemCallback<T>,
    private val recyclerView: RecyclerView,
    @LayoutRes private val layout : Int,
) : PagingDataAdapter<T, VH>(diffCallback) {

    //custom text height and image corner
    @DimenRes private var skeletonLineSpacing : Int? = null
    @DimenRes private var skeletonCorner : Int? = null

    private var externalLoadState: ((CombinedLoadStates) -> Unit)? = null

    //enable or disable skeleton effect
    private var skeletonLoadingEnabled : Boolean = true

    //number of skeleton item effect
    private var skeletonItemCount : Int = 10

    //more loading state
    var newPageLoading = MutableLiveData(false)

    init {
        handleLoadState()
    }

    /**
     * Observes load state changes for refresh and append operations.
     *
     * - Shows shimmer loading during initial load (`refresh`).
     * - Toggles `newPageLoading` LiveData during paginated loads (`append`).
     * - Invokes external load state listener if provided.
     *
     * This method helps centralize and automate UI feedback based on paging state.
     */
    private fun handleLoadState() {
        addLoadStateListener { loadStates ->
            when (loadStates.refresh) {
                is LoadState.Loading -> {
                    showSkeletonLoading()
                }
                is LoadState.NotLoading -> {
                    hideSkeletonLoading()
                }
                is LoadState.Error -> {}
            }

            when (loadStates.append) {
                is LoadState.Loading -> {
                    showNewPageLoading()
                }
                is LoadState.NotLoading -> {
                    hideNewPageLoading()
                }
                is LoadState.Error -> {}
            }

            externalLoadState?.invoke(loadStates)
        }
    }

    private fun showNewPageLoading(){
        if (!skeletonLoadingEnabled)
            return
        newPageLoading.value = true
    }

    private fun hideNewPageLoading(){
        if (!skeletonLoadingEnabled)
            return
        newPageLoading.value = false
    }

    private fun showSkeletonLoading(){
        if (!skeletonLoadingEnabled)
            return
        recyclerView.loadSkeleton(layout) {
            itemCount(skeletonItemCount)
            if (skeletonLineSpacing != null) lineSpacing(dpToPx(skeletonLineSpacing!!))
            if (skeletonCorner != null) cornerRadius(dpToPx(skeletonCorner!!))
        }
    }

    private fun hideSkeletonLoading(){
        if (!skeletonLoadingEnabled)
            return
        recyclerView.hideSkeleton()
    }

    //enable or disable skeleton effect
    fun enableSkeletonLoading(){
        skeletonLoadingEnabled = true
    }

    fun disableSkeletonLoading(){
        skeletonLoadingEnabled = false
    }

    //number of skeleton item effect
    fun changeSkeletonItemCount(itemCount: Int){
        skeletonItemCount = itemCount
    }

    /**
     * Sets an external listener to observe load state changes.
     * The provided listener will be invoked with the current `CombinedLoadStates` whenever the load state changes.
     * This allows external code to react to loading, success, and error states.
     * @param listener A lambda function that receives `CombinedLoadStates` as a parameter.
     */
    fun loadStateListener(listener: (CombinedLoadStates) -> Unit) {
        externalLoadState = listener
    }

    /**
     * Configures the changeSkeletonTextLineSpacing and changeSkeletonImageCornerSize(skeleton) loading effect.
     * - Allows customization of the line spacing and corner radius for the shimmer effect.
     * - These values will be applied when the shimmer loading is displayed.
     * @param lineSpacing Optional resource ID for the line spacing between shimmer items.
     * @param corner Optional resource ID for the corner radius of the shimmer items.
     */
    fun changeSkeletonTextLineSpacing(@DimenRes lineSpacing : Int? = null){
       skeletonLineSpacing = lineSpacing
    }

    fun changeSkeletonImageCornerSize(@DimenRes corner : Int? = null){
        skeletonCorner = corner
    }

    private fun dpToPx(@DimenRes dp: Int): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            (recyclerView.context).resources.getDimension(dp),
            recyclerView.context.resources.displayMetrics
        )
    }

}