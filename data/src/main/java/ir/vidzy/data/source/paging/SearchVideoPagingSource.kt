package ir.vidzy.data.source.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.api.SearchApiService
import ir.vidzy.data.extension.toLoadResult
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.delay

class SearchVideoPagingSource(private val api: SearchApiService, private val name: String) :
    PagingSource<Int, Video>() {
    override fun getRefreshKey(state: PagingState<Int, Video>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val currentPage = params.key ?: 1

        delay(4000)
        return api.searchForVideo(
            offset = (currentPage - 1) * params.loadSize,
            pageSize = params.loadSize,
            name = name
        ).toLoadResult(currentPage, params.loadSize) { response ->
            response.result?.map { it.toDomain() } ?: emptyList()
        }
    }
}