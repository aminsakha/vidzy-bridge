package ir.vidzy.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import ir.vidzy.data.datasource.paging.SearchVideoPagingDataSource
import ir.vidzy.data.datasource.remote.SearchVideoRemoteDataSource
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISearchVideoRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class SearchVideoRepository
@Inject
constructor(private val searchVideoRemoteDataSource: SearchVideoRemoteDataSource) :
    ISearchVideoRepository {

    override fun searchForVideoPaging(
        pageSize: Int,
        name: String,
        searchType: SearchType,
        stopAfterFirstPage: Boolean,
        initialPage: Int,
    ): Flow<PagingData<Video>> =
        Pager(
            initialKey = initialPage,
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = {
                SearchVideoPagingDataSource(
                    dataSource = searchVideoRemoteDataSource,
                    name = name,
                    searchType = searchType,
                    pageSize = pageSize,
                    stopAfterFirstPage = stopAfterFirstPage,
                )
            },
        )
            .flow
}
