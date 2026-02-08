package ir.vidzy.domain.repository

import androidx.paging.PagingData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface ISearchVideoRepository {

    suspend fun searchVideo(
        searchText: String,
        page: Int,
        searchType: SearchType
    ): Result<List<Video>>

    fun searchForVideoPaging(pageSize: Int, name: String): Flow<PagingData<Video>>

}