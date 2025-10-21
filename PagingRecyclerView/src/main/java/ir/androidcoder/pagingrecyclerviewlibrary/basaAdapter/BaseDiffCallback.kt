package ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter

import androidx.recyclerview.widget.DiffUtil

/**
 * A generic implementation of `DiffUtil.ItemCallback` for comparing items and their contents.
 *
 * - `areItemsTheSame` compares whether two items are the same based on a custom callback.
 * - `areContentsTheSame` compares whether the contents of two items are the same based on a custom callback.
 *
 * This class can be used to optimize list updates by efficiently determining whether items
 * or their contents have changed.
 *
 * @param T The type of items to be compared.
 * @param areItemsTheSameCallback A callback to check if two items are the same.
 * @param areContentsTheSameCallback A callback to check if two items' contents are the same.
 */
class BaseDiffCallback<T : Any>(
    private val areItemsTheSameCallback: (oldItem: T, newItem: T) -> Boolean,
    private val areContentsTheSameCallback: (oldItem: T, newItem: T) -> Boolean
) : DiffUtil.ItemCallback<T>() {

    override fun areItemsTheSame(oldItem: T, newItem: T): Boolean {
        return areItemsTheSameCallback(oldItem, newItem)
    }

    override fun areContentsTheSame(oldItem: T, newItem: T): Boolean {
        return areContentsTheSameCallback(oldItem, newItem)
    }

}