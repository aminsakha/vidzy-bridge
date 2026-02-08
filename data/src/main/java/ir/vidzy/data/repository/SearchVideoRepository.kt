package ir.vidzy.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import ir.vidzy.data.datasource.paging.SearchVideoPagingDataSource
import ir.vidzy.data.datasource.remote.SearchVideoRemoteDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISearchVideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchVideoRepository @Inject constructor(
    private val searchVideoRemoteDataSource: SearchVideoRemoteDataSource
) : ISearchVideoRepository {

    override suspend fun searchVideo(
        searchText: String,
        page: Int,
        searchType: SearchType
    ): Result<List<Video>> =
        searchVideoRemoteDataSource.searchVideo(searchText, page, searchType)

    override fun searchForVideoPaging(pageSize: Int, name: String): Flow<PagingData<Video>> =
        Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { SearchVideoPagingDataSource(searchVideoRemoteDataSource, name) }
        ).flow

}