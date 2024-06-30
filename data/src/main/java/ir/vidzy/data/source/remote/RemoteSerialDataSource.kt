package ir.vidzy.data.source.remote

import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.SeasonItem
import ir.vidzy.data.model.response.VideoItem
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.source.cache.CachedSerialDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Video
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

class RemoteSerialDataSource @Inject constructor(
    private val serialApiService: SerialApiService,
    private val cachedSerialDataSource: CachedSerialDataSource
) {

    suspend fun getAllSerials(
        hasSubscription: Boolean,
        page: Int,
        pageSize: Int
    ): Result<List<Serial>> {
        return when (val response =
            serialApiService.getAllSerials(calculateOffsetFromPageNum(page, pageSize), pageSize)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { it.toDomain(hasSubscription) })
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

    suspend fun searchSerial(page: Int, name: String): Result<List<Serial>> {
        return when (val response =
            serialApiService.searchSerial(calculateOffsetFromPageNum(page, 50), 50, name = name)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { item ->
                    if (item.isNotEmpty())
                        return Result.Success(item.map { it.toDomain(false) })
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
        hasSubscription: Boolean,
        serialId: Long,
        justUpdateCache: Boolean = false
    ): Result<List<Season>> {
        return when (val response = serialApiService.getSeasonsOfSerial(serialId)) {
            is NetworkResponse.Success -> {
                val seasons: MutableList<Season> = mutableListOf()
                val results = response.body.result?.map { it.toDomain(hasSubscription) }
                results?.let {
                    it.forEach { season ->
                        getEpisodesOfEachSeason(hasSubscription, season.entityId)?.let { episodes ->
                            season.episodes = episodes
                            if (!justUpdateCache)
                                EventBus.getDefault().post(season)
                            seasons.add(season)
                        }
                    }
                }

                return if (seasons.isNotEmpty()) {
                    cachedSerialDataSource.saveSerialSeasons(serialId, seasons)
                    Result.Success(arrayListOf())
                } else {
                    Result.Error(Error.NotFound)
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
        hasSubscription: Boolean,
        seasonId: Long
    ): List<Video>? {
        return when (val response = serialApiService.getEpisodesOfSeason(seasonId)) {
            is NetworkResponse.Success -> {
                return if (response.body.result.isNullOrEmpty())
                    null
                else
                    response.body.result.map { it.toDomain(hasSubscription) }
            }

            else -> null
        }
    }

    suspend fun getEpisodesOfSeason(hasSubscription: Boolean, seasonId: Long): Result<List<Video>> {
        return when (val response = serialApiService.getEpisodesOfSeason(seasonId)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { item -> item.toDomain(hasSubscription) })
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