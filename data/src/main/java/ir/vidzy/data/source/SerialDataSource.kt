package ir.vidzy.data.source

import ir.vidzy.data.source.remote.RemoteSerialDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class SerialDataSource @Inject constructor(
    private val remoteSerialDataSource: RemoteSerialDataSource, ) {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>> {
        return remoteSerialDataSource.getAllSerials(
            page,
            pageSize
        )
    }

    suspend fun searchSerial(page: Int, name: String): Result<List<Serial>> =
        remoteSerialDataSource.searchSerial(page, name)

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