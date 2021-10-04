package ir.vidzy.data.source.cache

import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import javax.inject.Inject

class CachedSerialDataSource @Inject constructor(private val cacher: Cacher) {

    suspend fun getSerialSeasons(serialId: Long): Result<List<Season>> {
        if (cacher.serialCacheExists(serialId)) {
            val items = cacher.getSerial(serialId)

            if (!items.isNullOrEmpty())
                return Result.Success(items)
        }
        return Result.Error(Error.NoCache)
    }

    suspend fun saveSerialSeasons(serialId: Long, seasons: List<Season>) {
        cacher.saveSerial(serialId, seasons)
    }
}