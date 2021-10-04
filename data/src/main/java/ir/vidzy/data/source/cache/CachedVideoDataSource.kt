package ir.vidzy.data.source.cache

import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.model.VideoGroup
import javax.inject.Inject
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result

class CachedVideoDataSource @Inject constructor(private val cacher: Cacher) {

    /**
     * Query
     */

    suspend fun getHomeQueryVideos(): Result<List<VideoGroup>> {
        if (cacher.homeQueryCacheExists()) {
            val items = cacher.getHomeQueryVideo()

            if (!items.isNullOrEmpty())
                return Result.Success(items)
        }
        return Result.Error(Error.NoCache)
    }

    suspend fun saveHomeQueryVideos(videoGroup: List<VideoGroup>) {
        cacher.saveHomeQuery(videoGroup)
    }

    /**
     * Tags
     */

    suspend fun getHomeTagsVideos(): Result<List<VideoGroup>> {
        if (cacher.homeTagCacheExists()) {
            val items = cacher.getHomeTagsVideo()

            if (!items.isNullOrEmpty())
                return Result.Success(items)
        }
        return Result.Error(Error.NoCache)
    }

    suspend fun saveHomeTagVideos(videoGroup: List<VideoGroup>) {
        cacher.saveHomeTag(videoGroup)
    }


}