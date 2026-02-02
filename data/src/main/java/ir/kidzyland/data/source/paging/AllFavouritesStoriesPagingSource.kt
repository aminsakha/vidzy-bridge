package ir.kidzyland.data.source.paging


import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.kidzyland.domain.models.story.Story


/**
 * A generic PagingSource implementation that loads paginated data from a remote API.
 * Handles pagination keys and maps API responses to domain models for use with Paging 3.
 *
 * Override `load` to call your API and convert the result using a transformation function.
 * Override `getRefreshKey` to provide the key for reloading data after invalidation.
 */
class AllFavouritesStoriesPagingSource(
    private val loadResult: suspend (offset: Int, pageSize: Int, currentPage: Int) -> LoadResult<Int, Story>
) :
    PagingSource<Int, Story>() {
    override fun getRefreshKey(state: PagingState<Int, Story>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Story> {
        val currentPage = params.key ?: 1
        val offset = (currentPage - 1) * params.loadSize

        return loadResult(offset, params.loadSize, currentPage)
    }

}