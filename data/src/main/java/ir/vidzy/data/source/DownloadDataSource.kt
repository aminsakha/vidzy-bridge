package ir.vidzy.data.source

import ir.kidzy.logger.Logger
import ir.vidzy.data.api.DownloadApiService
import ir.vidzy.data.db.dao.VideoDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.mappers.toEntity
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.DownloadConstants.DOWNLOAD_RANGE
import ir.vidzy.data.util.DownloadConstants.DOWNLOAD_SAVE_RANGE
import ir.vidzy.data.util.DownloadConstants.DOWNLOAD_TRY_AGAIN_MAX_COUNTER
import ir.vidzy.data.util.DownloadConstants.LINK_NOT_FOUND
import ir.vidzy.data.util.DownloadConstants.NOTHING_FETCH_DATA_ERROR_CODE
import ir.vidzy.data.util.DownloadConstants.TOKEN_EXPIRED
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DownloadStream
import ir.vidzy.domain.model.DownloadVideo
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import javax.inject.Inject

class DownloadDataSource @Inject constructor(
    private val downloadApiService: DownloadApiService,
    private val videoDataSource: VideoDataSource,
    private val videoDAO: VideoDAO,
    private val vidzyPreferences: VidzyPreferences,
) {

    /**
     * api service
     */
    suspend fun downloadRequest(entityId: Long, videoQuality: Int): Result<DownloadStream> {
        return when (val response =
            downloadApiService.downloadRequest(entityId, videoQuality)) {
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

    fun performDownloadVideo(
        video: Video, offset: Int, range: Int
    ): Flow<Result<DownloadVideo>> = flow {


        var downloadingVideo = video
        var offset = offset
        var range = range
        var resultArrays: ByteArray = byteArrayOf()
        var downloadRetryCounter = 0
        var downloadedArraySize = offset.toLong()


        // update
        updateAsIsDownloadingVideo(downloadingVideo)
        Logger.d(
            "vidzyDownload",
            "update ${downloadingVideo.name} as downloading video ****"
        )

        while (offset < downloadingVideo.size!!) {
            try {

                Logger.d(
                    "vidzyDownload",
                    "download started from $offset  to   ${offset + range}"
                )
                val response =
                    downloadApiService.downloadNewChunk(
                        downloadingVideo.downloadLink!!,
                        "$offset-$range",
                        vidzyPreferences.userToken!!
                    ).byteStream().readBytes()


                downloadRetryCounter = 0
                resultArrays = resultArrays.plus(response)
                downloadedArraySize += response.size
                downloadingVideo.downloadedBytes = downloadedArraySize

                Logger.d(
                    "vidzyDownload",
                    "resultArrays size  is : ${resultArrays.size} and response.bytes().size is : ${response.size}"
                )

                if (resultArrays.size > DOWNLOAD_SAVE_RANGE) {
                    emit(Result.Success(DownloadVideo(downloadingVideo!!, false, resultArrays)))
                    resultArrays = byteArrayOf()
                }

                offset += response.size

                emit(Result.Success(DownloadVideo(downloadingVideo, false, byteArrayOf())))

                /*videoRepositoryUseCase.updateVideoDownloadedBytes(
                    downloadingVideo!!.entityId,
                    resultArrays.size
                )*/


                if (offset >= downloadingVideo.size!!) {
                    Logger.d(
                        "vidzyDownload",
                        "offset is bigger than downloadVideoSize and download is finished !"
                    )

                    emit(Result.Success(DownloadVideo(downloadingVideo!!, false, resultArrays)))
                    resultArrays = byteArrayOf()

                    val resul = updateDownloadVideoAsDownloaded(downloadingVideo)
                    if (resul) {
                        publishDownloadEvent(video.entityId)
                        getNextDownloadingVideo()?.let {
                            Logger.d(
                                "vidzyDownload",
                                "Next Video name is : ${it.name}"
                            )
                            emit(Result.Success(DownloadVideo(it, true, byteArrayOf())))

                        } ?: kotlin.run {
                            Logger.d("vidzyDownload", "There is no next video !")
                            emit(Result.Error(Error.FinishDownload))
                        }
                    } else {
                        emit(Result.Error(Error.FinishDownload))
                    }


                } else if (offset + range >= video.size!!) {
                    range = downloadingVideo.size!!.toInt() - offset
                    Logger.d("vidzyDownload", "new range is : $range")
                    continue
                } else {
                    continue
                }

            } catch (e: Exception) {
                Logger.d("vidzyDownload", "big exception is : ${e.message}")
                if (e is HttpException) {
                    when (e.code()) {
                        NOTHING_FETCH_DATA_ERROR_CODE -> {
                            if (downloadRetryCounter <= DOWNLOAD_TRY_AGAIN_MAX_COUNTER) {
                                downloadRetryCounter += 1
                                continue
                            } else {
                                emit(
                                    Result.Success(
                                        DownloadVideo(
                                            downloadingVideo!!,
                                            false,
                                            resultArrays
                                        )
                                    )
                                )
                                updateAsErrorVideo(downloadingVideo)
                                getNextDownloadingVideo()?.let {
                                    emit(Result.Success(DownloadVideo(it, true, byteArrayOf())))
                                } ?: kotlin.run {
                                    emit(Result.Error(Error.FinishDownload))
                                }
                            }
                        }

                        TOKEN_EXPIRED -> {
                            when (val result = videoDataSource.refreshToken()) {
                                is Result.Success -> {
                                    Logger.d(
                                        "vidzyDownload",
                                        "refreshTokenAndContinueDownloading Success , token is :  ${result.data}"
                                    )
                                    continue
                                }

                                is Result.Error -> {
                                    Logger.d(
                                        "vidzyDownload",
                                        "refreshTokenAndContinueDownloading failed , message is :  ${result.error}"
                                    )
                                    updateAsErrorVideo(downloadingVideo)
                                    getNextDownloadingVideo()?.let {
                                        emit(Result.Success(DownloadVideo(it, true, byteArrayOf())))
                                    } ?: kotlin.run {
                                        emit(Result.Error(Error.FinishDownload))
                                    }
                                }
                            }

                        }

                        LINK_NOT_FOUND -> {
                            when (val result =
                                downloadRequest(
                                    downloadingVideo!!.entityId,
                                    240
                                )) {
                                is Result.Success -> {
                                    downloadingVideo.downloadLink = result.data.progressiveLink
                                    Logger.d(
                                        "vidzyDownload",
                                        "refreshTokenAndContinueDownloading Success , link is :  ${result.data.progressiveLink}"
                                    )
                                    continue
                                }

                                is Result.Error -> {
                                    Logger.d(
                                        "vidzyDownload",
                                        "refreshTokenAndContinueDownloading failed , message is :  ${result.error}"
                                    )
                                    updateAsErrorVideo(downloadingVideo)
                                    getNextDownloadingVideo()?.let {
                                        emit(Result.Success(DownloadVideo(it, true, byteArrayOf())))
                                    } ?: kotlin.run {
                                        emit(Result.Error(Error.FinishDownload))
                                    }
                                }
                            }

                        }

                        else -> {
                            updateAsErrorVideo(downloadingVideo)
                            getNextDownloadingVideo()?.let {
                                emit(Result.Success(DownloadVideo(it, true, byteArrayOf())))
                            } ?: kotlin.run {
                                emit(Result.Error(Error.FinishDownload))
                            }
                        }
                    }
                } else {
                    Logger.d(
                        "vidzyDownload",
                        "exception is not https exception "
                    )
                    updateAsPausedVideo(video)
                    getNextDownloadingVideo()?.let {
                        emit(Result.Success(DownloadVideo(it, true, byteArrayOf())))
                    } ?: kotlin.run {
                        emit(Result.Error(Error.FinishDownload))
                    }
                }
            }
        }
    }

    suspend fun publishDownloadEvent(entityId: Long): Result<Unit> {
        return when (val result = downloadApiService.publishDownloadEvent(entityId)) {
            is NetworkResponse.Success -> {
                Logger.d(
                    "vidzyDownload",
                    "publishDownloadEvent success"
                )
                Result.Success(Unit)
            }

            else -> {
                Logger.d(
                    "vidzyDownload",
                    "publishDownloadEvent failed"
                )
                Result.Error(Error.Unknown)
            }
        }
    }


    /**
     * local cache
     */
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
        return true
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
//        val mobile = vidzyPreferences.loggedInMobileNumber
        val mobile = null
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

    suspend fun getNextPlayingVideo(entityId: Long): Video? {
        val list = videoDAO.getAllDownloadedVideos()
        val playingVideo = videoDAO.getVideo(entityId)
        if (!list.isNullOrEmpty() && playingVideo != null) {
            for (video in list) {
                if (video.entityId != entityId && video.id > playingVideo.id) {
                    return video.toDomain()
                }
            }
            if (list[list.lastIndex].entityId == playingVideo.entityId) {
                return list[0]?.toDomain()
            }
        } else {
            return null
        }
        return null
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