package ir.vidzy.data.datasource.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.datasource.remote.SearchVideoRemoteDataSource
import ir.vidzy.data.extension.mapPagingResultOrError
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video

class SearchVideoPagingDataSource(
    private val dataSource: SearchVideoRemoteDataSource,
    private val name: String,
    private val searchType: SearchType = SearchType.Home,
    private val pageSize: Int,
    private val stopAfterFirstPage: Boolean = false,
) : PagingSource<Int, Video>() {
    override fun getRefreshKey(state: PagingState<Int, Video>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val currentPage = params.key ?: 1
        val result =
            dataSource
                .searchVideo(
                    searchText = name,
                    page = currentPage,
                    pageSize = pageSize,
                    searchType = searchType,
                )
                .mapPagingResultOrError(page = currentPage, pageSize = pageSize)

        if (!stopAfterFirstPage || currentPage != 1) return result
        return when (result) {
            is LoadResult.Page ->
                LoadResult.Page(data = result.data, prevKey = result.prevKey, nextKey = null)

            is LoadResult.Error -> result
            is LoadResult.Invalid -> result
        }
    }
}
