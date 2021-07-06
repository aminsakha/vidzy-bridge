package ir.vidzy.data.source.remote

import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.source.cache.CachedSerialDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Episode
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import javax.inject.Inject

class RemoteSerialDataSource @Inject constructor(
    private val serialApiService: SerialApiService,
    private val cachedSerialDataSource: CachedSerialDataSource
){

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>> {
        return when (val response = serialApiService.getAllSerials(calculateOffsetFromPageNum(page, pageSize), pageSize)) {
            is NetworkResponse.Success -> {
                val serials = response.body.result
                Result.Success(serials.map {it.toDomain()})
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getSeasonsOfSerial(serialId: Long): Result<List<Season>> {
        return when (val response = serialApiService.getSeasonsOfSerial(serialId)) {
            is NetworkResponse.Success -> {
                val seasons = response.body.result
                Result.Success(seasons.map {it.toDomain()})
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Episode>> {
        return when (val response = serialApiService.getEpisodesOfSeason(seasonId)) {
            is NetworkResponse.Success -> {
                val seasons = response.body.result
                Result.Success(seasons.map {it.toDomain()})
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int) : Int{
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize + 1
        }
    }
}