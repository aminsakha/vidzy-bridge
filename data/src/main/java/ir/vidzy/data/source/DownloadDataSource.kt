package ir.vidzy.data.source

import android.content.Context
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
import ir.vidzy.data.util.FileUtil
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DownloadStream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.util.DownloadListener
import kotlinx.coroutines.flow.Flow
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
    private val fileUtil: FileUtil,
    private val context: Context
) {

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
        return fileUtil.getFilesDirFilesPath()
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


    suspend fun performDownloadVideo(
        video: Video, downloadListener: DownloadListener
    ): Result<Video> {

        var downloadingVideo = video
        var offset = 0
        var range = DOWNLOAD_RANGE
        var resultArrays: ByteArray = byteArrayOf()
        var downloadRetryCounter = 0

        //first initialization
        var downloadedArraySize = getDownloadedBytes(downloadingVideo.videoHash!!)
        if (downloadingVideo.size!!.minus(downloadedArraySize) > range) {
            offset = downloadedArraySize.toInt()
            range = DOWNLOAD_RANGE
        } else {
            offset = downloadedArraySize.toInt()
            range = downloadingVideo.size!!.minus(downloadedArraySize).toInt()
        }

        // update
        updateAsIsDownloadingVideo(downloadingVideo)
        Logger.d(
            "vidzyDownload",
            "update ${downloadingVideo.name} as downloading video ****"
        )

        while (true) {
            try {
                val response =
                    downloadApiService.downloadNewChunk(
                        downloadingVideo.downloadLink!!,
                        "$offset-$range",
                        vidzyPreferences.userToken!!
                    ).byteStream().readBytes()

                Logger.d(
                    "vidzyDownload",
                    "resultArrays size  is : ${resultArrays.size} and response.bytes().size is : ${response.size}"
                )



                downloadRetryCounter = 0
                resultArrays = resultArrays.plus(response)
                downloadedArraySize += response.size

                Logger.d(
                    "vidzyDownload",
                    "downloadedArraySize size  is : $downloadedArraySize and videoSize is ${downloadingVideo.size} "
                )

                if (resultArrays.size > DOWNLOAD_SAVE_RANGE) {
                    try {
                        Logger.d("vidzyDownload", "resul array is : ${resultArrays.size}")
                        writeBytesToFile(
                            "${fileUtil.getFilesDirFilesPath()}/${downloadingVideo.videoHash}",
                            resultArrays
                        )
                        Logger.d("vidzyDownload", "writeBytesToFile success ")
                        resultArrays = byteArrayOf()
                    } catch (e: Exception) {
                        Logger.d(
                            "vidzyDownload",
                            "writeBytesToFile failed , exception is : ${e.message}"
                        )
                    }
                }



                offset += range

                downloadingVideo.downloadedBytes = downloadedArraySize

                downloadListener.onProgress(
                    downloadingVideo!!,
                    (downloadedArraySize.toFloat().div(downloadingVideo.size!!) * 100).toInt()
                )

                /*videoRepositoryUseCase.updateVideoDownloadedBytes(
                    downloadingVideo!!.entityId,
                    resultArrays.size
                )*/


                if (offset >= downloadingVideo.size!!) {
                    Logger.d(
                        "vidzyDownload",
                        "offset is bigger than downloadVideoSize and download is finished !"
                    )

                    try {
                        saveFile(downloadingVideo.videoHash!!, resultArrays)
                        val resul = updateDownloadVideoAsDownloaded(downloadingVideo)
                        if (resul) {
                            getNextDownloadingVideo()?.let {
                                //resetDownloadValues
                                offset = 0
                                range = DOWNLOAD_RANGE
                                resultArrays = byteArrayOf()

                                Logger.d(
                                    "vidzyDownload",
                                    "Next Video command is :   and its name is :   ${it.name}"
                                )
                                return Result.Success(it)

                            } ?: kotlin.run {
                                Logger.d("vidzyDownload", "There is no next video !")
                                return Result.Error(Error.FinishDownload)
                            }
                        } else {
                            return Result.Error(Error.FinishDownload)
                        }

                    } catch (e: Exception) {
                        Logger.d("vidzyDownload", "file write Exception is :  ${e.message}")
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
                                saveFile(downloadingVideo.videoHash!!, resultArrays)
                                updateAsErrorVideo(downloadingVideo)
                                getNextDownloadingVideo()?.let {
                                    return Result.Success(it)
                                } ?: kotlin.run {
                                    return Result.Error(Error.FinishDownload)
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
                                    continue
                                }
                                is Result.Error -> {
                                    Logger.d(
                                        "vidzyDownload",
                                        "refreshTokenAndContinueDownloading failed , message is :  ${result.error}"
                                    )
                                    updateAsErrorVideo(downloadingVideo)
                                }
                            }

                        }
                        else -> {
                            updateAsErrorVideo(downloadingVideo)
                            getNextDownloadingVideo()?.let {
                                return Result.Success(it)
                            } ?: kotlin.run {
                                return Result.Error(Error.FinishDownload)
                            }
                        }
                    }
                } else {
                    updateAsPausedVideo(video)
                    return getNextDownloadingVideo()?.let {
                        Result.Success(it)
                    } ?: kotlin.run {
                        return Result.Error(Error.FinishDownload)
                    }
                }
            }
        }


    }

    private fun saveFile(videoHash: String, resultArrays: ByteArray) {
        val file = File("${fileUtil.getFilesDirFilesPath()}/${videoHash}")
        Logger.d("vidzyDownload", "file write pass is :   ${context.filesDir.path} ")

        if (!file.exists()) {
            file.createNewFile()
            Logger.d("vidzyDownload", "file write is created ! ")
        }

        writeBytesToFile(
            "${fileUtil.getFilesDirFilesPath()}/${videoHash}",
            resultArrays
        )
        Logger.d("vidzyDownload", "file write is written  ! ")
    }


    private fun writeBytesToFile(fileOutput: String, bytes: ByteArray) {
        val saltOutFile = FileOutputStream(fileOutput, true)
        saltOutFile.write(bytes)
        saltOutFile.close()
    }

    private fun getDownloadedBytes(videoHash: String): Long {
        return try {
            val file = File("${fileUtil.getFilesDirFilesPath()}/$videoHash")
            file.length()
        } catch (e: java.lang.Exception) {
            0
        }
    }


}