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
 * A generic PagingSource implementation that loads paginated data from a remote API. Handles
 * pagination keys and maps API responses to domain models for use with Paging 3.
 *
 * Override `load` to call your API and convert the result using a transformation function. Override
 * `getRefreshKey` to provide the key for reloading data after invalidation.
 */
class SearchedStoriesPagingSource(
    private val storyName: String,
    private val imageBaseUrl: String,
    private val api: StoryApiService,
) : PagingSource<Int, SearchedStoryState>() {
    override fun getRefreshKey(state: PagingState<Int, SearchedStoryState>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            (anchorPosition - state.config.initialLoadSize / 2).coerceAtLeast(0)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SearchedStoryState> {
        val offset = params.key ?: 0

        val data = api.searchStory(name = storyName, offset = offset, pageSize = params.loadSize)

        if (
            offset == 0 && data is NetworkResponse.Success && data.body.result.isNullOrEmpty()
        ) {
            val favoritesData = api.mostFavoritesStories(offset = 0, size = params.loadSize)

            return when (favoritesData) {
                is NetworkResponse.Success -> {
                    val list =
                        favoritesData.body.result?.map {
                            it.toDomain(isSearched = false, imageBaseUrl = imageBaseUrl)
                        }
                            ?: emptyList()
                    LoadResult.Page(data = list, prevKey = null, nextKey = null)
                }

                else -> LoadResult.Error(Error.EmptyResult)
            }
        }

        return data.toLoadResult(offset = offset, pageSize = params.loadSize) { response ->
            response.result?.map {
                it.toDomain(isSearched = true, imageBaseUrl = imageBaseUrl)
            } ?: emptyList()
        }
    }
}
