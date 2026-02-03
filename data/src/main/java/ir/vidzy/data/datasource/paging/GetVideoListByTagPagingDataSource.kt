package ir.vidzy.data.datasource.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.datasource.remote.VideoRemoteDataSource
import ir.vidzy.data.extension.mapPagingResultOrError
import ir.vidzy.domain.model.Video

class GetVideoListByTagPagingDataSource(
    private val dataSource: VideoRemoteDataSource,
    private val tags: List<String>
) : PagingSource<Int, Video>() {
    override fun getRefreshKey(state: PagingState<Int, Video>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val currentPage = params.key ?: 1
        return dataSource.getVideoListByTag(
            tags = tags,
            page = currentPage,
            pageSize = params.loadSize
        ).mapPagingResultOrError(currentPage, params.loadSize)
    }
}