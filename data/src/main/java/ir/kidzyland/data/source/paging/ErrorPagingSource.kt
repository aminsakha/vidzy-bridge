package ir.kidzyland.data.source.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.kidzyland.domain.base.Error

/**
 * A simple implementation of `PagingSource` that always returns an error. This class is typically
 * used as a fallback when the user is not logged in or for testing purposes.
 * - `load` always returns a `LoadResult.Error` with a custom error (`Error.NotLoggedIn`).
 * - `getRefreshKey` is overridden to return `null`, meaning no refresh key is used.
 *
 * @param T The type of data being paged. This class can be used with any type of data.
 */
class ErrorPagingSource<T : Any> : PagingSource<Int, T>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        return LoadResult.Error(Error.NotLoggedIn)
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? = null
}
