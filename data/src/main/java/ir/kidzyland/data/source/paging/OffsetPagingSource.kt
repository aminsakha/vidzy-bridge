package ir.kidzyland.data.source.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.kidzyland.domain.base.Result

class OffsetPagingSource<T : Any>(
    private val loadPage: suspend (offset: Int, size: Int) -> Result<List<T>>,
) : PagingSource<Int, T>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val offset = params.key ?: 0
        return when (val result = loadPage(offset, params.loadSize)) {
            is Result.Success ->
                LoadResult.Page(
                    data = result.data,
                    prevKey =
                        if (offset == 0) null
                        else (offset - params.loadSize).coerceAtLeast(0),
                    nextKey =
                        if (result.data.size < params.loadSize) null
                        else offset + result.data.size,
                )

            is Result.Error -> LoadResult.Error(result.error)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            (anchorPosition - state.config.initialLoadSize / 2).coerceAtLeast(0)
        }
}
