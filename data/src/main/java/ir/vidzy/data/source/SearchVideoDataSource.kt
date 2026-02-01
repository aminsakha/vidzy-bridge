package ir.vidzy.data.source

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.SearchApiService
import ir.vidzy.data.extension.handleError
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.source.paging.SearchVideoPagingSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class SearchVideoDataSource @Inject constructor(
    private val searchApiService: SearchApiService
) : BaseDataSource() {

    suspend fun searchVideo(
        searchText: String,
        page: Int,
        searchType: SearchType
    ): Result<List<Video>> {
        return when (searchType) {
            SearchType.Film -> searchFilm(page, searchText)
            SearchType.Serial -> searchSerial(page, searchText)
            else -> searchVideo(page, searchText)
        }
    }

    suspend fun searchSerial(page: Int, name: String): Result<List<Video>> {
        return when (val response =
            searchApiService.searchSerial(calculateOffsetFromPageNum(page, 50), 50, name = name)) {
            is NetworkResponse.Success -> {
                val data = response.body.result
                if (data.isNullOrEmpty())
                    return Result.Error(Error.NotFound)

                return Result.Success(data.map { it.toDomain() })
            }

            else -> handleError(response)
        }
    }

    suspend fun searchVideo(page: Int, name: String): Result<List<Video>> {
        return when (val response =
            searchApiService.searchForVideo(calculateOffsetFromPageNum(page, 50), name = name)) {
            is NetworkResponse.Success -> {
                val data = response.body.result
                if (data.isNullOrEmpty())
                    return Result.Error(Error.NotFound)

                return Result.Success(data.map { it.toDomain() })
            }

            else -> handleError(response)
        }
    }

    suspend fun searchFilm(page: Int, name: String): Result<List<Video>> {
        return when (val response =
            searchApiService.searchFilm(calculateOffsetFromPageNum(page, 50), name = name)) {
            is NetworkResponse.Success -> {
                val data = response.body.result
                if (data.isNullOrEmpty())
                    return Result.Error(Error.NotFound)

                return Result.Success(data.map { it.toDomain() })
            }

            else -> handleError(response)
        }
    }

    fun searchForVideoPaging(pageSize: Int, name: String): Pager<Int, Video> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { SearchVideoPagingSource(searchApiService, name) }
    )
}