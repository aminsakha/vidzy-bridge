package ir.vidzy.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.source.paging.GetAllSerialsPagingSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class RemoteSerialDataSource @Inject constructor(
    private val serialApiService: SerialApiService,
) {

    suspend fun getAllSerials(
        page: Int,
        pageSize: Int
    ): Result<List<Serial>> {
        return when (val response =
            serialApiService.getAllSerials(calculateOffsetFromPageNum(page, pageSize), pageSize)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { it.toDomain() })
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun getAllSerialsPaging(pageSize: Int): Pager<Int, Serial> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { GetAllSerialsPagingSource(serialApiService) }
    )

    suspend fun searchSerial(page: Int, name: String): Result<List<Serial>> {
        return when (val response =
            serialApiService.searchSerial(calculateOffsetFromPageNum(page, 50), 50, name = name)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { item ->
                    if (item.isNotEmpty())
                        return Result.Success(item.map { it.toDomain() })
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getSeasonsOfSerialWithEpisodes(
        serialId: Long,
    ): Result<List<Season>> {
        return when (val response = serialApiService.getSeasonsOfSerial(serialId)) {
            is NetworkResponse.Success -> {
                val results = response.body.result?.map { it.toDomain() }
                results?.let {
                    Result.Success(it)
                } ?: run {
                    Result.Success(arrayListOf())
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun getEpisodesOfEachSeason(
        seasonId: Long
    ): List<Video>? {
        return when (val response = serialApiService.getEpisodesOfSeason(seasonId)) {
            is NetworkResponse.Success -> {
                return if (response.body.result.isNullOrEmpty())
                    null
                else
                    response.body.result.map { it.toDomain() }
            }

            else -> null
        }
    }

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> {
        return when (val response = serialApiService.getEpisodesOfSeason(seasonId)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { item -> item.toDomain() })
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }
}