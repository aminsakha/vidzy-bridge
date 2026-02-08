package ir.vidzy.data.datasource.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.datasource.remote.SearchVideoRemoteDataSource
import ir.vidzy.data.extension.mapPagingResultOrError
import ir.vidzy.domain.model.Video

class SearchVideoPagingDataSource(
    private val dataSource: SearchVideoRemoteDataSource,
    private val name: String
) :
    PagingSource<Int, Video>() {
    override fun getRefreshKey(state: PagingState<Int, Video>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val currentPage = params.key ?: 1
        return dataSource.searchVideo(
            name = name,
            page = currentPage
        ).mapPagingResultOrError(page = currentPage, pageSize = params.loadSize)
    }
}