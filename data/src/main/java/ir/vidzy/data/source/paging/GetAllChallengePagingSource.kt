package ir.vidzy.data.source.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.vidzy.data.api.ChallengeApiService
import ir.vidzy.data.extensions.toLoadResult
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.domain.model.Challenge

class GetAllChallengePagingSource(private val api: ChallengeApiService) :
    PagingSource<Int, Challenge>() {
    override fun getRefreshKey(state: PagingState<Int, Challenge>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Challenge> {
        val currentPage = params.key ?: 1

        return api.getAllChallenges(
            pageSize = params.loadSize,
            offset = (currentPage - 1) * params.loadSize
        )
            .toLoadResult(currentPage, params.loadSize) { response ->
                response.result?.map { it.toDomain() } ?: emptyList()
            }
    }
}