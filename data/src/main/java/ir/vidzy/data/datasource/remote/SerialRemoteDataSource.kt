package ir.vidzy.data.datasource.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.source.paging.GetAllSerialsPagingSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class SerialRemoteDataSource @Inject constructor(private val serialApiService: SerialApiService) {

    suspend fun getAllSerials(
        page: Int,
        pageSize: Int
    ): Result<List<Video>> =
        serialApiService.getAllSerials(
            offset = calculateOffsetFromPageNum(page, pageSize),
            pageSize = pageSize
        ).mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain() },
            emptyError = Error.Unknown
        )

    fun getAllSerialsPaging(pageSize: Int): Pager<Int, Video> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { GetAllSerialsPagingSource(serialApiService) }
    )

    suspend fun getSeasonsOfSerialWithEpisodes(
        serialId: Long,
    ): Result<List<Season>> =
        serialApiService.getSeasonsOfSerial(serialId)
            .mapEntitiesOrError(
                getList = { if (it.result.isNullOrEmpty()) emptyList() else it.result },
                mapItem = { it.toDomain() }
            )

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> =
        serialApiService.getEpisodesOfSeason(seasonId)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound
            )
}