package ir.vidzy.data.source

import android.util.Log
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.db.dao.VideoDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.mappers.toEntity
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.FileUtil
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.net.HttpURLConnection
import javax.inject.Inject

class VideoDataSource @Inject constructor(
    private val videoApiService: VideoApiService,
    private val authApiService: AuthApiService,
    private val vidzyPreferences: VidzyPreferences,
    private val videoDAO: VideoDAO,
    private val fileUtil: FileUtil
) {

    fun getToken(): String? = vidzyPreferences.userToken

    suspend fun refreshToken(): Result<String> {
        if (vidzyPreferences.refreshToken.isNullOrEmpty())
            Result.Error(Error.Unknown)

        if (vidzyPreferences.isTokenExpired()) {
            return when (val response =
                vidzyPreferences.refreshToken?.let { authApiService.refreshToken(it) }) {
                is NetworkResponse.Success -> {
                    response.body.singleResult?.let {
                        vidzyPreferences.userToken = it.accessToken
                        vidzyPreferences.refreshToken = it.refreshToken
                        vidzyPreferences.updateTokenTime()
                        return Result.Success(it.accessToken)
                    }
                    Result.Error(Error.NotLoggedIn)
                }
                else -> {
                    Result.Error(Error.NotLoggedIn)
                }
            }
        } else {
            return vidzyPreferences.userToken?.let {
                Result.Success(it)
            } ?: kotlin.run {
                Result.Error(Error.NotLoggedIn)
            }
        }
    }


    fun getDefaultQuality(): String = vidzyPreferences.defaultVideoQuality

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getRelatedVideos(videoId, calculateOffsetFromPageNum(page))) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { item -> item.toDomain(vidzyPreferences.hasSubscription()) })
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getVideo(videoId: Long): Result<Video> {
        return when (val response = videoApiService.getVideoHash(videoId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain(vidzyPreferences.hasSubscription()))
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getNextVideo(videoId: Long): Result<Video> {
        return when (val response = videoApiService.getNextVideo(videoId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain(vidzyPreferences.hasSubscription()))
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun createPlayedEvent(entityId: Long, postId: Long) {
        videoApiService.createPlayEvent(entityId, postId)
    }


    /**
     * Get the home page's videos
     */
    suspend fun getHomePageVideos(page: Int): Result<List<VideoGroup>> {
        return when (val response =
            videoApiService.getHomePageVideos(calculateOffsetFromPageNum(page))) {
            is NetworkResponse.Success -> {
                response.body.result?.let { listItem ->
                    if (listItem.isNotEmpty()) {
                        return Result.Success(listItem.map { it.toDomain(vidzyPreferences.hasSubscription()) })
                    }
                }
                return Result.Error(Error.NotFound)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Get the home page's data (banners and videos)
     */
    suspend fun getHomePageData(page: Int): Result<List<HomeGroup>> {
        return when (val response =
            videoApiService.getHomePageData(calculateOffsetFromPageNum(page))) {
            is NetworkResponse.Success -> {
                response.body.result?.let { listItem ->
                    if (listItem.isNotEmpty()) {
                        return Result.Success(listItem.map { it.toDomain(vidzyPreferences.hasSubscription()) })
                    }
                }
                return Result.Error(Error.NotFound)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Search For videos
     */
    suspend fun searchForVideo(page: Int, name: String): Result<List<Video>> {
        return when (val response =
            videoApiService.searchForVideo(calculateOffsetFromPageNum(page), name = name)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { item ->
                    if (item.isNotEmpty())
                        return Result.Success(item.map { it.toDomain(vidzyPreferences.hasSubscription()) })
                }
                Result.Error(Error.NotFound)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Stream
     */
    suspend fun registerVideoForStream(
        videoId: Long,
        flavor: String
    ): Result<Stream> {
        return when (val response =
            videoApiService.registerHlsVideo(videoId, getDefaultQuality(), flavor)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { item ->
                    val userToken = vidzyPreferences.userToken ?: vidzyPreferences.guestToken
                    userToken?.let {
                        return Result.Success(
                            item.toDomain(
                                it,
                                vidzyPreferences.defaultVideoQuality
                            )
                        )
                    } ?: kotlin.run {
                        return Result.Error(Error.Unknown)
                    }

                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
            }
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun changeVideoForStream(produceLink: String, videoId: Long): Result<Stream> {
        return when (val response =
            videoApiService.changeVideo(produceLink, videoId, getDefaultQuality())) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { item ->
                    val userToken = vidzyPreferences.userToken ?: vidzyPreferences.guestToken

                    userToken?.let {
                        return Result.Success(
                            item.toDomain(
                                it,
                                vidzyPreferences.defaultVideoQuality
                            )
                        )
                    } ?: kotlin.run {
                        return Result.Error(Error.Unknown)
                    }
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
            }
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int = 50): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }

    suspend fun getFreeVideos(page: Int, pageSize: Int): Result<List<Video>> {
        return when (val response = videoApiService.getFreeVideos(
            calculateOffsetFromPageNum(page, pageSize),
            pageSize,
            0,
            0
        )) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    if (it.isNotEmpty()) {
                        return Result.Success(it.map { item -> item.toDomain(true) })
                    }
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }

        }
    }

    suspend fun getVideoStreamState(videoHash: String): Result<StreamState> {
        return when (val response = videoApiService.getVideoStreamState(videoHash)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    if (it.isNotEmpty()) {
                        val newList = it.map { item -> item.toDomain() }
                        val hlsStreamState =
                            newList.find { item -> item.streamType == StreamType.HLS && item.segmentStatus == "DONE" }
                        val mpegStreamState =
                            newList.find { item -> item.streamType == StreamType.MPEG_DASH && item.segmentStatus == "DONE" }

                        hlsStreamState?.let { streamState ->
                            return Result.Success(streamState)
                        } ?: kotlin.run {
                            mpegStreamState?.let {
                                return Result.Success(mpegStreamState)
                            } ?: kotlin.run {
                                Result.Error(Error.NotFound)
                            }
                        }
                    }
                }
                Result.Error(Error.NotFound)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }

        }
    }

    /**
     * Films
     */

    suspend fun getAllFilms(filmName: String, page: Int, pageSize: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getAllFilms(
                filmName,
                calculateOffsetFromPageNum(page, pageSize),
                pageSize
            )) {
            is NetworkResponse.Success -> {
                response.body.result?.let { list ->
                    Result.Success(list.map { item ->
                        item.toDomain(
                            vidzyPreferences.hasSubscription()
                        )
                    })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun downloadRequest(entityId: Long, videoQuality: Int): Result<DownloadStream> {
        Log.d(
            "DownloadHelper",
            "entity id is :  $entityId   , token is  :  ${vidzyPreferences.userToken}"
        )
        return when (val response =
            videoApiService.downloadRequest(entityId, videoQuality)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { item ->
                    return vidzyPreferences.userToken?.let {
                        Result.Success(item.toDomain(it))
                    } ?: kotlin.run {
                        Result.Error(Error.NotLoggedIn)
                    }
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
            }
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun getFilmsBanners(): Result<List<FilmBanner>> {
        return when (val response = videoApiService.getFilmsBanners()) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    Result.Success(response.body.result.map { item -> item.toDomain() })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun saveVideo(video: Video): Boolean {
        //save video model to db
        videoDAO.saveVideo(video.toEntity())
        //delete extra files
//        deleteExtraDownloadedVideos()
        //delete extra records
//        videoDAO.necessaryRemove()
        return true
    }

    suspend fun removeVideo(video: Video): Boolean {
        videoDAO.remove(video.entityId)
        fileUtil.deleteFile(video.videoHash!!)
        return true
    }

    private suspend fun deleteExtraDownloadedVideos() {
        val result = videoDAO.getExtraVideos()
        for (item in result) {
            fileUtil.deleteFile("${item.videoHash}")
        }
    }

    suspend fun getAllCachedVideo(): Result<List<Video>> {
        val result = videoDAO.getAllDownloadedVideos()
        return result?.let {
            Result.Success(result.map { item -> item.toDomain() })
        } ?: kotlin.run {
            Result.Error(Error.NotFound)
        }
    }

    fun getAllDownloadVideo(): Flow<List<Video>> {
        val mobile = vidzyPreferences.loggedInMobileNumber
        mobile?.let {
            return videoDAO.getAllVideos(it)
                .map { list -> list!!.map { item -> item.toDomain() } }
        } ?: kotlin.run {
            return videoDAO.getAllVideos()
                .map { list -> list!!.map { item -> item.toDomain() } }
        }
    }

    suspend fun isVideoExist(entityId: Long): Boolean {
        return videoDAO.isVideoExist(entityId)
    }

    fun getRootDirPath(): String? {
        return fileUtil.getRootDirPath()
    }

    fun updateDownloadVideoAsDownloaded(video: Video): Boolean {
        return videoDAO.updateDownloadVideoAsDownloaded(
            video.entityId,
            downloadedBytes = video.size!!
        ) > -1
    }

    fun isExistNotCompletedVideo(): Boolean? {
        return videoDAO.isExistNotCompletedVideo()
    }

    suspend fun isDownloadedVideo(entityId: Long): Boolean {
        return videoDAO.isDownloadedVideo(entityId = entityId)
    }

    fun getNextDownloadingVideo(): Video? {
        return videoDAO.getNextDownloadingVideo()?.toDomain()
    }

    fun updateAsPausedVideo(video: Video): Boolean {
        return videoDAO.updateAsPausedVideo(video.entityId, video.downloadedBytes!!) > -1
    }

    fun updateAsErrorVideo(video: Video): Boolean {
        return videoDAO.updateAsErrorVideo(video.entityId, video.downloadedBytes!!) > -1
    }

    fun updateAsIsDownloadingVideo(video: Video): Boolean {
        return videoDAO.updateAsIsDownloadingVideo(video.entityId) > -1
    }

    fun updateVideoDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean {
        return videoDAO.updateVideoDownloadedBytes(entityId, downloadedBytes) > -1
    }


}