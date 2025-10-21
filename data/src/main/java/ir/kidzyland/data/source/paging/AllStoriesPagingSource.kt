package ir.kidzyland.data.source.paging


import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.util.toLoadResult
import ir.kidzyland.domain.models.SingleStory


/**
 * A generic PagingSource implementation that loads paginated data from a remote API.
 * Handles pagination keys and maps API responses to domain models for use with Paging 3.
 *
 * Override `load` to call your API and convert the result using a transformation function.
 * Override `getRefreshKey` to provide the key for reloading data after invalidation.
 */
class AllStoriesPagingSource(
    private val tagTreeCode: Long,
    private val api: StoryApiService
) :
    PagingSource<Int, SingleStory>() {
    override fun getRefreshKey(state: PagingState<Int, SingleStory>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SingleStory> {
        val currentPage = params.key ?: 1
        val offset = (currentPage -1) * params.loadSize

        return api.getAllProductsOfCategory(
            id = tagTreeCode,
            offset = offset,
            pageSize = params.loadSize
        )
            .toLoadResult(currentPage, pageSize = params.loadSize) { response ->
                response.result?.map { it.toDomain() } ?: emptyList()
            }
    }
}