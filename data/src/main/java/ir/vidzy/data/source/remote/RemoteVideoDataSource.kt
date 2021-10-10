package ir.vidzy.data.source.remote

import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.cache.CachedVideoDataSource
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

class RemoteVideoDataSource @Inject constructor(
    private val videoApiService: VideoApiService,
    private val authApiService: AuthApiService,
    private val cachedVideoDataSource: CachedVideoDataSource
) {

    suspend fun refreshToken(vidzyPreferences: VidzyPreferences): Result<String> {
        if (vidzyPreferences.refreshToken.isNullOrEmpty())
            Result.Error(Error.Unknown)

        return when (val response =
            vidzyPreferences.refreshToken?.let { authApiService.refreshToken(it) }) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    vidzyPreferences.userToken = it.accessToken
                    vidzyPreferences.refreshToken = it.refreshToken
                    return Result.Success(it.accessToken)
                }
                Result.Error(Error.NotLoggedIn)
            }
            else -> {
                Result.Error(Error.NotLoggedIn)
            }
        }
    }

    suspend fun getRelatedVideos(hasSubscription: Boolean, videoId: Long, page: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getRelatedVideos(videoId, calculateOffsetFromPageNum(page, 50), 50)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { item -> item.toDomain(hasSubscription) })
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getVideo(hasSubscription: Boolean, videoId: Long): Result<Video> {
        return when (val response = videoApiService.getVideoHash(videoId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain(hasSubscription))
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Get videos of a query
     */

    suspend fun getMainPageQueryVideos(hasSubscription: Boolean): Result<List<VideoGroup>> {
        return when (val response = videoApiService.getMainPageLists()) {
            is NetworkResponse.Success -> {
                val videoGroups: MutableList<VideoGroup> = arrayListOf()
                response.body.result?.forEach { item ->
                    getVideosOfQuery(hasSubscription, item.queryName)?.let {
                        videoGroups.add(
                            VideoGroup(
                                item.title,
                                item.title,
                                it
                            )
                        )
                    }
                }
                return if (videoGroups.isNotEmpty()) {
                    cachedVideoDataSource.saveHomeQueryVideos(videoGroups)
                    Result.Success(videoGroups)
                } else {
                    Result.Error(Error.NotFound)
                }
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun getVideosOfQuery(hasSubscription: Boolean, query: String): List<Video>? {
        return when (val response = videoApiService.getMainPageListsItems(0, 30, query)) {
            is NetworkResponse.Success -> {
                if (!response.body.result.isNullOrEmpty()) {
                    return response.body.result.map { it.toDomain(hasSubscription) }
                }
                return null
            }
            else -> null
        }
    }

    /**
     * Get videos of a tag tree
     */

    suspend fun getMainPageTagsVideos(hasSubscription: Boolean, justUpdateCache: Boolean = false): Result<List<VideoGroup>> {
        return when (val response = videoApiService.getMainPageTags()) {
            is NetworkResponse.Success -> {
                val videoGroups: MutableList<VideoGroup> = arrayListOf()
                response.body.result?.forEach { item ->
                    val videos = getVideosOfTagTree(hasSubscription, item.tagName)
                    if (!videos.isNullOrEmpty()) {
                        val displayName = item.displayName ?: run { item.tagName }
                        val videoGroup = VideoGroup(displayName, item.tagName, videos)
                        if (!justUpdateCache)
                            EventBus.getDefault().post(videoGroup)
                        videoGroups.add(videoGroup)
                    }
                }
                cachedVideoDataSource.saveHomeTagVideos(videoGroups)
                Result.Success(arrayListOf())
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun getVideosOfTagTree(hasSubscription: Boolean, tagTree: String): List<Video>? {
        return when (val response = videoApiService.getAllProductsByTagTree(0, 30, true, tagTree)) {
            is NetworkResponse.Success -> {
                return response.body.result?.map { it.toDomain(hasSubscription) }
            }
            else -> null
        }
    }

    /**
     * Search For videos
     */

    suspend fun searchForVideo(hasSubscription: Boolean, page: Int, name: String): Result<List<Video>> {
        return when (val response =
            videoApiService.searchForVideo(calculateOffsetFromPageNum(page, 50), 50, name = name)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { item ->
                    if (item.isNotEmpty())
                        return Result.Success(item.map { it.toDomain(hasSubscription) })
                }
                Result.Error(Error.NotFound)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Fav & unFave
     */

    suspend fun getFavouriteVideos(hasSubscription: Boolean, page: Int, pageSize: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getFavourites(calculateOffsetFromPageNum(page, pageSize), pageSize)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    if (it.isNotEmpty())
                        return Result.Success(it.map { item -> item.toDomain(hasSubscription) })
                }
                Result.Error(Error.NotFound)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit> {
        return when (videoApiService.addToFavourites(entityId, postId)) {
            is NetworkResponse.Success -> Result.Success(Unit)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> {
        return when (videoApiService.removeFromFavourites(entityId, postId)) {
            is NetworkResponse.Success -> Result.Success(Unit)
            else -> Result.Error(Error.Unknown)
        }
    }


    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize + 1
        }
    }


}

