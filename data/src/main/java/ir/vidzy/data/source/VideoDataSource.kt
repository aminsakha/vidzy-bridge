package ir.vidzy.data.source

import com.google.gson.Gson
import ir.vidzy.data.model.response.adapter.NetworkResponse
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
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

class VideoDataSource @Inject constructor(
    private val remoteVideoDataSource: RemoteVideoDataSource,
    private val cachedVideoDataSource: CachedVideoDataSource,
    private val vidzyPreferences: VidzyPreferences
) {

    fun getToken(): String? = vidzyPreferences.userToken

    suspend fun refreshToken() : Result<String> = remoteVideoDataSource.refreshToken(vidzyPreferences)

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

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> = remoteVideoDataSource.getRelatedVideos(videoId, page)

    suspend fun getVideo(videoId: Long): Result<Video> = remoteVideoDataSource.getVideo(videoId)


    /**
     * Get videos of a query
     */

    suspend fun getMainPageQueryVideos(refresh: Boolean): Result<List<VideoGroup>> {
        if (refresh)
            return remoteVideoDataSource.getMainPageQueryVideos()

        return when (val cacheResult = cachedVideoDataSource.getHomeQueryVideos()) {
            is Result.Success -> {
                CoroutineScope(Dispatchers.IO).launch { remoteVideoDataSource.getMainPageQueryVideos() }
                cacheResult
            }
            else -> {
                remoteVideoDataSource.getMainPageQueryVideos()
            }
        }
    }

    /**
     * Get videos of a tag tree
     */

    suspend fun getMainPageTagsVideos(refresh: Boolean): Result<List<VideoGroup>> {
        if (refresh)
            return remoteVideoDataSource.getMainPageTagsVideos()

        return when (val cacheResult = cachedVideoDataSource.getHomeTagsVideos()) {
            is Result.Success -> {
                CoroutineScope(Dispatchers.IO).launch { remoteVideoDataSource.getMainPageTagsVideos(true) }
                cacheResult
            }
            else -> {
                remoteVideoDataSource.getMainPageTagsVideos()
            }
        }
    }

    /**
     * Search For videos
     */

    suspend fun searchForVideo(page: Int, name: String): Result<List<Video>> = remoteVideoDataSource.searchForVideo(page, name)

    /**
     * Fav & unFave
     */

    suspend fun getFavouriteVideos(page: Int, pageSize: Int): Result<List<Video>> = remoteVideoDataSource.getFavouriteVideos(page, pageSize)

    suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return remoteVideoDataSource.addToFavourites(entityId, postId)
    }

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return remoteVideoDataSource.removeFromFavourites(entityId, postId)
    }




}