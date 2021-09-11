package ir.vidzy.data.source

import com.google.gson.Gson
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

class VideoDataSource @Inject constructor(
    private val videoApiService: VideoApiService,
    private val tokenRefresher: TokenRefresher,
    private val vidzyPreferences: VidzyPreferences
) {

    fun getToken(): String? = vidzyPreferences.userToken

    suspend fun refreshToken() : Result<String> {
        val token = tokenRefresher.refreshToken()
        token?.let {
            return Result.Success(it)
        } ?: kotlin.run {
            return Result.Error(Error.NotLoggedIn)
        }
    }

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

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getRelatedVideos(videoId, calculateOffsetFromPageNum(page, 50), 50)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { item -> item.toDomain() })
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

    suspend fun getVideoHash(videoId: Long): Result<String> {
        return when (val response = videoApiService.getVideoHash(videoId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.videoHash?.let {
                    return Result.Success(it)
                }
                Result.Error(Error.AccessDenied)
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

    suspend fun getMainPageQueryVideos(): Result<List<VideoGroup>> {
        return when (val response = videoApiService.getMainPageLists()) {
            is NetworkResponse.Success -> {
                val videoGroups: MutableList<VideoGroup> = arrayListOf()
                response.body.result?.forEach { item ->
                    getVideosOfQuery(item.queryName)?.let {
                        videoGroups.add(
                            VideoGroup(
                                item.title,
                                it
                            )
                        )
                    }
                }
                return if (videoGroups.isNotEmpty())
                    Result.Success(videoGroups)
                else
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

    private suspend fun getVideosOfQuery(query: String): List<Video>? {
        return when (val response = videoApiService.getMainPageListsItems(query)) {
            is NetworkResponse.Success -> {
                if (!response.body.result.isNullOrEmpty()) {
                    return response.body.result.map { it.toDomain() }
                }
                return null
            }
            else -> null
        }
    }

    /**
     * Get videos of a tag tree
     */

    suspend fun getMainPageTagsVideos(): Result<List<VideoGroup>> {
        return when (val response = videoApiService.getMainPageTags()) {
            is NetworkResponse.Success -> {
                val videoGroups: MutableList<VideoGroup> = arrayListOf()
                response.body.result?.forEach { item ->
                    getVideosOfTagTree(item.name)?.let {
                        val videoGroup = VideoGroup(item.name, it)
                        EventBus.getDefault().post(videoGroup)
                        videoGroups.add(videoGroup)
                    }
                }
                Result.Success(videoGroups)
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

    private suspend fun getVideosOfTagTree(tagTree: String): List<Video>? {
        return when (val response = videoApiService.getAllProductsByTagTree(0, 10, tagTree)) {
            is NetworkResponse.Success -> {
                return response.body.result?.map { it.toDomain() }
            }
            else -> null
        }
    }

    /**
     * Search For videos
     */

    suspend fun searchForVideo(page: Int, name: String): Result<List<Video>> {
        return when (val response =
            videoApiService.searchForVideo(calculateOffsetFromPageNum(page, 50), 50, name = name)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { item ->
                    if (item.isNotEmpty())
                        return Result.Success(item.map { it.toDomain() })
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

    suspend fun getFavouriteVideos(page: Int, pageSize: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getFavourites(calculateOffsetFromPageNum(page, pageSize), pageSize)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    if (it.isNotEmpty())
                        return Result.Success(it.map { item -> item.toDomain() })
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
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (videoApiService.addToFavourites(entityId, postId)) {
            is NetworkResponse.Success -> Result.Success(Unit)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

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