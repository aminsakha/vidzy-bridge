package ir.vidzy.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import ir.vidzy.data.datasource.paging.GetAllSerialsPagingDataSource
import ir.vidzy.data.datasource.remote.SerialRemoteDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class SerialRepository
@Inject
constructor(private val serialRemoteDataSource: SerialRemoteDataSource) : ISerialRepository {

    override suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Video>> =
        serialRemoteDataSource.getAllSerials(page, pageSize)

    override fun getAllSerialsPaging(pageSize: Int): Flow<PagingData<Video>> =
        Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { GetAllSerialsPagingDataSource(serialRemoteDataSource) },
        )
            .flow

    override suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>> =
        serialRemoteDataSource.getSeasonsOfSerialWithEpisodes(serialId)

    override suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> =
        serialRemoteDataSource.getEpisodesOfSeason(seasonId)
}
