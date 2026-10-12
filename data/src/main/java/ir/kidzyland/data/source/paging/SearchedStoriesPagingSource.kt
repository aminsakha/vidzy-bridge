package ir.kidzyland.data.source.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.models.response.story.toSuggestedStoryDomain
import ir.kidzyland.data.util.toLoadResult
import ir.kidzyland.domain.models.story.Story

class SearchedStoriesPagingSource(
    private val storyName: String,
    private val imageBaseUrl: String,
    private val api: StoryApiService,
) : PagingSource<Int, Story>() {
    override fun getRefreshKey(state: PagingState<Int, Story>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            (anchorPosition - state.config.initialLoadSize / 2).coerceAtLeast(0)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Story> {
        val offset = params.key ?: 0

        val data = api.searchStory(name = storyName, offset = offset, pageSize = params.loadSize)

        return data.toLoadResult(offset = offset, pageSize = params.loadSize) { response ->
            response.result?.map {
                it.toSuggestedStoryDomain(imageBaseUrl)
            } ?: emptyList()
        }
    }
}
