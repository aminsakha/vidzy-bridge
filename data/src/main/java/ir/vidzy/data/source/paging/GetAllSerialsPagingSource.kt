package ir.vidzy.data.source.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.extension.toLoadResult
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.domain.model.Video

class GetAllSerialsPagingSource(private val api: SerialApiService) : PagingSource<Int, Video>() {
    override fun getRefreshKey(state: PagingState<Int, Video>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val currentPage = params.key ?: 1

        return api.getAllSerials(
            offset = (currentPage - 1) * params.loadSize,
            pageSize = params.loadSize
        )
            .toLoadResult(currentPage, params.loadSize) { response ->
                response.result?.map { it.toDomain() } ?: emptyList()
            }
    }
}