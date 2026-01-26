package ir.vidzy.data.repository

import androidx.paging.PagingData
import ir.vidzy.data.source.SearchVideoDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISearchVideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchVideoRepository @Inject constructor(
    private val searchVideoDataSource: SearchVideoDataSource
) : ISearchVideoRepository {

    override suspend fun searchVideo(
        searchText: String,
        page: Int,
        searchType: SearchType
    ): Result<List<Video>> =
        searchVideoDataSource.searchVideo(searchText, page, searchType)

    override fun searchForVideoPaging(pageSize: Int, name: String): Flow<PagingData<Video>> =
        searchVideoDataSource.searchForVideoPaging(pageSize, name).flow

}