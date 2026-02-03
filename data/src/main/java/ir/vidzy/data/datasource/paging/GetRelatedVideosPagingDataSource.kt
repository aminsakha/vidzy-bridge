package ir.vidzy.data.datasource.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.datasource.remote.VideoRemoteDataSource
import ir.vidzy.data.extension.mapPagingResultOrError
import ir.vidzy.domain.model.Video

class GetRelatedVideosPagingDataSource(
    private val dataSource: VideoRemoteDataSource,
    private val videoId: Long
) : PagingSource<Int, Video>() {
    override fun getRefreshKey(state: PagingState<Int, Video>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val currentPage = params.key ?: 1
        return dataSource.getRelatedVideos(
            videoId = videoId,
            page = currentPage,
            pageSize = params.loadSize
        ).mapPagingResultOrError(currentPage, params.loadSize)
    }
}