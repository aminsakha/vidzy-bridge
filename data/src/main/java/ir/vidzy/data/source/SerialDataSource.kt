package ir.vidzy.data.source

import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.cache.CachedSerialDataSource
import ir.vidzy.data.source.remote.RemoteSerialDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class SerialDataSource @Inject constructor(
    private val remoteSerialDataSource: RemoteSerialDataSource,
    private val cachedSerialDataSource: CachedSerialDataSource,
    private val vidzyPreferences: VidzyPreferences
) {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>> {
        return remoteSerialDataSource.getAllSerials(
            vidzyPreferences.hasSubscription(),
            page,
            pageSize
        )
    }

    suspend fun searchSerial(page: Int, name: String): Result<List<Serial>> =
        remoteSerialDataSource.searchSerial(page, name)

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>> {
//        return when (val cacheResult = cachedSerialDataSource.getSerialSeasons(serialId)) {
//            is Result.Success -> {
//                CoroutineScope(Dispatchers.IO).launch {
//                    remoteSerialDataSource.getSeasonsOfSerialWithEpisodes(
//                        vidzyPreferences.hasSubscription(),
//                        serialId,
//                        true
//                    )
//                }
//                cacheResult
//            }
//            else -> {
        return remoteSerialDataSource.getSeasonsOfSerialWithEpisodes(
            vidzyPreferences.hasSubscription(),
            serialId
        )
//            }
//        }
    }

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> {
        return remoteSerialDataSource.getEpisodesOfSeason(
            vidzyPreferences.hasSubscription(),
            seasonId
        )
    }

}