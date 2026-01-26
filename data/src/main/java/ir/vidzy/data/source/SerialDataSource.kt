package ir.vidzy.data.source

import androidx.paging.PagingData
import ir.vidzy.data.source.remote.RemoteSerialDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SerialDataSource @Inject constructor(
    private val remoteSerialDataSource: RemoteSerialDataSource, ) {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Video>> {
        return remoteSerialDataSource.getAllSerials(
            page,
            pageSize
        )
    }

    fun getAllSerialsPaging(pageSize: Int): Flow<PagingData<Video>> =
        remoteSerialDataSource.getAllSerialsPaging(pageSize).flow

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>> {
        return remoteSerialDataSource.getSeasonsOfSerialWithEpisodes(
            serialId
        )

    }

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> {
        return remoteSerialDataSource.getEpisodesOfSeason(
            seasonId
        )
    }

}