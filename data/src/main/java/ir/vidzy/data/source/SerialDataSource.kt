package ir.vidzy.data.source

import ir.vidzy.data.source.cache.CachedSerialDataSource
import ir.vidzy.data.source.remote.RemoteSerialDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Episode
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import javax.inject.Inject

class SerialDataSource @Inject constructor(
    private val remoteSerialDataSource: RemoteSerialDataSource,
    private val cachedSerialDataSource: CachedSerialDataSource
) {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>> {
        return remoteSerialDataSource.getAllSerials(page, pageSize)
    }

    suspend fun getSeasonsOfSerial(serialId: Long): Result<List<Season>> {
        return remoteSerialDataSource.getSeasonsOfSerial(serialId)
    }

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Episode>> {
        return remoteSerialDataSource.getEpisodesOfSeason(seasonId)
    }

}