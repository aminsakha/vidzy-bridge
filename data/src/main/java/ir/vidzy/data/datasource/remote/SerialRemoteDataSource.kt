package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SerialRemoteDataSource @Inject constructor(private val serialApiService: SerialApiService) {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Video>> =
        serialApiService
            .getAllSerials(offset = calculateOffsetFromPageNum(page, pageSize), pageSize = pageSize)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.Unknown,
            )

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>> =
        serialApiService
            .getSeasonsOfSerial(serialId)
            .mapEntitiesOrError(
                getList = { if (it.result.isNullOrEmpty()) emptyList() else it.result },
                mapItem = { it.toDomain() },
            )

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> =
        serialApiService
            .getEpisodesOfSeason(seasonId)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound,
            )
}
