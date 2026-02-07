package ir.kidzyland.data.source.paging


import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.story.toDomain
import ir.kidzyland.data.util.toLoadResult
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.models.story.SearchedStoryState


/**
 * A generic PagingSource implementation that loads paginated data from a remote API.
 * Handles pagination keys and maps API responses to domain models for use with Paging 3.
 *
 * Override `load` to call your API and convert the result using a transformation function.
 * Override `getRefreshKey` to provide the key for reloading data after invalidation.
 */
class SearchedStoriesPagingSource(
    private val storyName: String,
    private val api: StoryApiService
) :
    PagingSource<Int, SearchedStoryState>() {
    override fun getRefreshKey(state: PagingState<Int, SearchedStoryState>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SearchedStoryState> {
        val currentPage = params.key ?: 1
        val offset = (currentPage - 1) * params.loadSize

        val data = api.searchStory(
            name = storyName,
            offset = offset,
            pageSize = params.loadSize
        )


        if (currentPage == 1 && data is NetworkResponse.Success && data.body.result.isNullOrEmpty()) {
            val favoritesData = api.mostFavoritesStories(offset = 0, size = params.loadSize)

            return when (favoritesData) {
                is NetworkResponse.Success -> {
                    val list =
                        favoritesData.body.result?.map { it.toDomain(isSearched = false) }
                            ?: emptyList()
                    LoadResult.Page(
                        data = list,
                        prevKey = null,
                        nextKey = null
                    )
                }

                else -> LoadResult.Error(Error.EmptyResult)
            }
        }

        return data.toLoadResult(currentPage, pageSize = params.loadSize) { response ->
            response.result?.map { it.toDomain(isSearched = true) } ?: emptyList()
        }
    }
}