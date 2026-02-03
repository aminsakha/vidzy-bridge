package ir.vidzy.data.datasource.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.datasource.remote.ChallengeRemoteDataSource
import ir.vidzy.data.extension.mapPagingResultOrError
import ir.vidzy.domain.model.Challenge

class GetAllChallengePagingDataSource(private val dataSource: ChallengeRemoteDataSource) :
    PagingSource<Int, Challenge>() {
    override fun getRefreshKey(state: PagingState<Int, Challenge>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Challenge> {
        val currentPage = params.key ?: 1
        return dataSource
            .getAllChallenges(page = currentPage, pageSize = params.loadSize)
            .mapPagingResultOrError(page = currentPage, pageSize = params.loadSize)
    }
}