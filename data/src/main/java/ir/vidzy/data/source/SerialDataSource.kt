package ir.vidzy.data.source

import ir.vidzy.data.source.cache.CachedSerialDataSource
import ir.vidzy.data.source.remote.RemoteSerialDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SerialDataSource @Inject constructor(
    private val remoteSerialDataSource: RemoteSerialDataSource,
    private val cachedSerialDataSource: CachedSerialDataSource
) {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>> {
        return remoteSerialDataSource.getAllSerials(page, pageSize)
    }

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>> {
        return when (val cacheResult = cachedSerialDataSource.getSerialSeasons(serialId)) {
            is Result.Success -> {
                CoroutineScope(Dispatchers.IO).launch { remoteSerialDataSource.getSeasonsOfSerialWithEpisodes(serialId, true) }
                cacheResult
            }
            else -> {
                remoteSerialDataSource.getSeasonsOfSerialWithEpisodes(serialId)
            }
        }
    }

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> {
        return remoteSerialDataSource.getEpisodesOfSeason(seasonId)
    }

}