package ir.vidzy.domain.repository

import androidx.paging.PagingData
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface ISearchVideoRepository {

    fun searchForVideoPaging(
        pageSize: Int,
        name: String,
        searchType: SearchType = SearchType.Home,
        stopAfterFirstPage: Boolean = false,
        initialPage: Int = 1,
    ): Flow<PagingData<Video>>

}
