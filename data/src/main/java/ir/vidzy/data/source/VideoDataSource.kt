package ir.vidzy.data.source

import com.google.gson.Gson
import ir.vidzy.data.BuildConfig
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.model.entity.FavEntity
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.cache.CachedVideoDataSource
import ir.vidzy.data.source.remote.RemoteVideoDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class VideoDataSource @Inject constructor(
    private val remoteVideoDataSource: RemoteVideoDataSource,
    private val cachedVideoDataSource: CachedVideoDataSource,
    private val vidzyPreferences: VidzyPreferences
) {

    fun getToken(): String? = vidzyPreferences.userToken

    suspend fun refreshToken(): Result<String> =
        remoteVideoDataSource.refreshToken(vidzyPreferences)

    fun getDefaultQuality(): String = vidzyPreferences.defaultVideoQuality ?: kotlin.run { BuildConfig.DEFAULT_QUALITY }

    suspend fun saveLastSeenVideo(video: Video) {
        vidzyPreferences.lastSeenVideo = Gson().toJson(video)
    }

    suspend fun getLastSeenVideo(): Video? {
        val videoJson = vidzyPreferences.lastSeenVideo
        videoJson?.let {
            try {
                return Gson().fromJson(it, Video::class.java)
            } catch (e: Exception) {

            }
        }
        return null
    }

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> =
        remoteVideoDataSource.getRelatedVideos(vidzyPreferences.hasSubscription(), videoId, page)

    suspend fun getVideo(videoId: Long): Result<Video> =
        remoteVideoDataSource.getVideo(vidzyPreferences.hasSubscription(), videoId)

    suspend fun createPlayedEvent(entityId: Long, postId: Long) = remoteVideoDataSource.createPlayedEvent(entityId, postId)


    /**
     * Get videos of a query
     */

    suspend fun getMainPageQueryVideos(refresh: Boolean): Result<List<VideoGroup>> {
//        if (refresh)
            return remoteVideoDataSource.getMainPageQueryVideos(vidzyPreferences.hasSubscription())

//        return when (val cacheResult = cachedVideoDataSource.getHomeQueryVideos()) {
//            is Result.Success -> {
//                CoroutineScope(Dispatchers.IO).launch {
//                    remoteVideoDataSource.getMainPageQueryVideos(
//                        vidzyPreferences.hasSubscription()
//                    )
//                }
//                cacheResult
//            }
//            else -> {
//                remoteVideoDataSource.getMainPageQueryVideos(vidzyPreferences.hasSubscription())
//            }
//        }
    }

    /**
     * Get videos of a tag tree
     */

    suspend fun getMainPageTagsVideos(refresh: Boolean): Result<List<VideoGroup>> {
//        if (refresh)
            return remoteVideoDataSource.getMainPageTagsVideos(vidzyPreferences.hasSubscription())

//        return when (val cacheResult = cachedVideoDataSource.getHomeTagsVideos()) {
//            is Result.Success -> {
//                CoroutineScope(Dispatchers.IO).launch {
//                    remoteVideoDataSource.getMainPageTagsVideos(
//                        vidzyPreferences.hasSubscription(),
//                        true
//                    )
//                }
//                cacheResult
//            }
//            else -> {
//                remoteVideoDataSource.getMainPageTagsVideos(vidzyPreferences.hasSubscription())
//            }
//        }
    }

    /**
     * Search For videos
     */

    suspend fun searchForVideo(page: Int, name: String): Result<List<Video>> =
        remoteVideoDataSource.searchForVideo(vidzyPreferences.hasSubscription(), page, name)


}