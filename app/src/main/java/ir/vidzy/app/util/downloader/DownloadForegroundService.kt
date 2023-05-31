package ir.vidzy.app.util.downloader

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.PRIORITY_MIN
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_RANGE
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_SAVE_RANGE
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.app.util.downloader.DownloadConstants.LINK_NOT_FOUND
import ir.vidzy.app.util.downloader.DownloadConstants.NOTHING_FETCH_DATA_ERROR_CODE
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DownloadState
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.*
import okhttp3.ResponseBody
import org.greenrobot.eventbus.EventBus
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject


@AndroidEntryPoint
class DownloadForegroundService : Service(), DownloadListener {


    var offset = 0
    var range = DOWNLOAD_RANGE
    var resultArrays: ByteArray = byteArrayOf()
    var downloadedArraySize: Int = 0

    private val saveRange = DOWNLOAD_SAVE_RANGE

    //    var videoSize: Long = 0
    var downloadingVideo: Video? = null

    lateinit var downloadListener: DownloadListener
    lateinit var notificationBuilder: NotificationCompat.Builder
    lateinit var downloadNotification: Notification

    var downloadJob: Disposable? = null

    @Inject
    lateinit var videoRepositoryUseCase: VideoRepositoryUseCase

    private var downloadRetryCounter = 0


    override fun onCreate() {
        super.onCreate()
        Logger.d("vidzyDownload","onCreate is called ")

        downloadListener = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d("vidzyDownload","onStartCommand is called  , command is :  ${intent?.getStringExtra(DOWNLOAD_COMMAND_KEY)}")

        intent?.let {

            val command = it.getStringExtra(DOWNLOAD_COMMAND_KEY)

            if (command == DOWNLOAD_COMMAND_START || command == DOWNLOAD_COMMAND_RESUME) {

                if (downloadingVideo != null) {
                    it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY)?.let { video ->
                        updateAsIsDownloadingVideo(video as Video)
                    }
                } else {
                    downloadingVideo = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video

                    notificationBuilder =
                        ir.vidzy.app.notification.NotificationManager.getDownloadNotification(
                            applicationContext, NotificationModel(
                                NotificationType.ALERT,
                                12,
                                1,
                                "",
                                "",
                                null,
                                null,
                                123
                            )
                        )

                    notificationBuilder.setOnlyAlertOnce(true)

                    downloadNotification = notificationBuilder.setOngoing(true)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("در حال دانلود ...")
                        .setPriority(PRIORITY_MIN)
                        .setCategory(Notification.CATEGORY_SERVICE)
                        .build()

                    startForeground(1, downloadNotification)


                    downloadVideoFile(applicationContext, downloadingVideo!!)
                }
            } else {

                val video = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video
                if (downloadingVideo != null && video.entityId == downloadingVideo!!.entityId) {
                    downloadJob?.dispose()
                    saveFile(applicationContext, DownloadState.IS_PAUSED)
                } else
                    updateAsPausedVideo(video)
            }
        }

        return START_NOT_STICKY
    }


    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("vidzyDownload","onBind is called ")
        return null
    }

    override fun onError(errorCode: Int, errorMessage: String) {
        Logger.d("vidzyDownload","onError ,  errorCode is  :  $errorCode")
        Logger.d("vidzyDownload","onError ,  errorMessage is  :  $errorMessage")

        if (errorCode == LINK_NOT_FOUND || errorCode == NOTHING_FETCH_DATA_ERROR_CODE) {

            CoroutineScope(Dispatchers.Main).launch{
                Toaster.message(applicationContext, errorMessage, Toast.LENGTH_LONG)
            }
        }

        stopDownloadService()

    }

    private fun stopDownloadService() {
        stopForeground(true)
        stopSelf()
    }

    override fun onDownloadCompleted(video: Video) {
        Logger.d("vidzyDownload","onDownloadCompleted , video model is :   ${video.name}")
    }

    override fun onProgress(video: Video, downloadedPercent: Int) {
        Logger.d("vidzyDownload","onProgress , video model is :   ${video.name} and downloadPercent is :   $downloadedPercent")

        ir.vidzy.app.notification.NotificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            video.size!!,
            downloadedPercent * video.size!! / 100,
            video.name
        )

        EventBus.getDefault()
            .post(EventBusModel(video.name, downloadedPercent, video.entityId))
    }

    override fun onDestroy() {
        downloadingVideo?.let {
            updateAsPausedVideo(it)
        }
        super.onDestroy()
        Logger.d("vidzyDownload","onDestroy is called ")
    }

    private fun downloadVideoFile(
        context: Context,
        video: Video
    ) {
        CoroutineScope(Dispatchers.IO).launch {

            val preferences = VidzyPreferences(
                context.getSharedPreferences(
                    "VidzyPreferences",
                    MODE_PRIVATE
                )
            )
            Logger.d("vidzyDownload","token is : ${preferences.userToken}")
            Logger.d("vidzyDownload","link is :   ${video.downloadLink}")


            val api = AppFactory.getApi("http://sandbox-offline-stream.pod.ir:80/")


            downloadedArraySize = getDownloadedBytes(video.videoHash!!).size
            if (video.size!!.minus(downloadedArraySize) > DOWNLOAD_RANGE) {
                offset = downloadedArraySize
                range = DOWNLOAD_RANGE
            } else {
                offset = downloadedArraySize
                range = video.size!!.minus(downloadedArraySize).toInt()
            }

            videoRepositoryUseCase.updateAsIsDownloadingVideo(downloadingVideo!!)


            getNewChunk(context, api, preferences, video.downloadLink!!, video.size!!.toLong())
        }
    }

    private fun getNewChunk(
        context: Context,
        api: AppApi,
        preferences: VidzyPreferences,
        downloadLink: String,
        videoSize: Long
    ) {

        Logger.d("vidzyDownload","get file from $offset with range $range ")
        downloadJob = api.progressive(
            downloadLink,
            "$offset-$range",
            preferences.userToken
        )
            .subscribeOn(Schedulers.io())
            .observeOn(Schedulers.io())
            .subscribe(
                { response: ResponseBody ->

                    downloadRetryCounter = 0
                    val response = response.bytes()
                    resultArrays = resultArrays.plus(response)
                    downloadedArraySize += response.size

                    Logger.d("vidzyDownload","resultArrays size  is : ${resultArrays.size} and response.bytes().size is : ${response.size}")
                    Logger.d("vidzyDownload","downloadedArraySize size  is : $downloadedArraySize and videoSize is $videoSize ")

                    if (resultArrays.size > saveRange) {
                        try {
                            Logger.d("vidzyDownload", "resul array is : ${resultArrays.size}")
                            writeBytesToFile(
                                "${applicationContext.filesDir.path}/${downloadingVideo!!.videoHash}",
                                resultArrays
                            )
                            Logger.d("vidzyDownload","writeBytesToFile success ")
                            resultArrays = byteArrayOf()
                        } catch (e: Exception) {
                            Logger.d("vidzyDownload","writeBytesToFile failed , exception is : ${e.message}")
                        }
                    }



                    offset += range

                    downloadListener.onProgress(
                        downloadingVideo!!,
                        (downloadedArraySize.toFloat().div(videoSize) * 100).toInt()
                    )

                    /*videoRepositoryUseCase.updateVideoDownloadedBytes(
                        downloadingVideo!!.entityId,
                        resultArrays.size
                    )*/

                    downloadingVideo!!.downloadedBytes = downloadedArraySize.toLong()


                    if (offset >= videoSize) {
                        Logger.d("vidzyDownload","offset is bigger than downloadVideoSize and download is finished !")
                        saveFile(context, DownloadState.DOWNLOAD_COMPLETED)
                    } else if (offset + range >= videoSize) {
                        range = videoSize.toInt() - offset
                        Logger.d("vidzyDownload","new range is : $range")
                        getNewChunk(context, api, preferences, downloadLink, videoSize)
                    } else {
                        getNewChunk(context, api, preferences, downloadLink, videoSize)
                    }
                }
            ) { throwable: Throwable ->
                if (throwable is HttpException) {
                    val exception = throwable as HttpException
                    Logger.d("vidzyDownload","exception message is : ${exception.message()}")
                    Logger.d("vidzyDownload","exception code is : ${exception.code()}")
                    when (val code = throwable.code()) {
                        NOTHING_FETCH_DATA_ERROR_CODE -> {
                            if (downloadRetryCounter <= DownloadConstants.DOWNLOAD_TRY_AGAIN_MAX_COUNTER) {
                                getNewChunk(context, api, preferences, downloadLink, videoSize)

                            } else
                                saveFile(context, DownloadState.HAS_ERROR)
                            downloadListener.onError(
                                NOTHING_FETCH_DATA_ERROR_CODE,
                                "دریافت ویدیو با مشکل مواجه شده است "
                            )
                        }
                        DownloadConstants.TOKEN_EXPIRED -> {
                            CoroutineScope(Dispatchers.IO).launch {
                                when (val result = videoRepositoryUseCase.refreshToken()) {
                                    is Result.Success -> {
                                        Logger.d("vidzyDownload","refreshTokenAndContinueDownloading Success , token is :  ${result.data}")
                                        getNewChunk(
                                            context,
                                            api,
                                            preferences,
                                            downloadLink,
                                            videoSize
                                        )
                                    }
                                    is Result.Error -> {
                                        Logger.d("vidzyDownload","refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                                        downloadListener.onError(
                                            DownloadConstants.TOKEN_EXPIRED,
                                            "token expired !! "
                                        )
                                    }
                                }
                            }
                        }
                        LINK_NOT_FOUND -> {
                            CoroutineScope(Dispatchers.IO).launch {
                                when (val result = videoRepositoryUseCase.downloadRequest(
                                    downloadingVideo!!.entityId,
                                    240
                                )) {
                                    is Result.Success -> {

                                        getNewChunk(
                                            context,
                                            api,
                                            preferences,
                                            result.data.progressiveLink,
                                            result.data.size.toLong()
                                        )
                                    }
                                    is Result.Error -> {
                                        Logger.d("vidzyDownload","refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                                        downloadListener.onError(
                                            LINK_NOT_FOUND,
                                            "لینک دانلود مورد نظر یافت نشد ! "
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            saveFile(context, DownloadState.HAS_ERROR)
                        }
                    }
                } else {
                    Logger.d("vidzyDownload","exception is  not HttpException , message is : ${throwable.message}")
                    saveFile(context, DownloadState.HAS_ERROR)
                }
            }
    }

    private fun saveFile(context: Context, downloadState: DownloadState) {
        val file = File("${context.filesDir.path}/${downloadingVideo!!.videoHash}")
        Logger.d("vidzyDownload","file write pass is :   ${context.filesDir.path} ")

        try {
            if (!file.exists()) {
                file.createNewFile()
                Logger.d("vidzyDownload","file write is created ! ")
            }

            writeBytesToFile(
                "${applicationContext.filesDir.path}/${downloadingVideo!!.videoHash}",
                resultArrays
            )
            Logger.d("vidzyDownload","file write is written  ! ")
            CoroutineScope(Dispatchers.IO).launch {

                val resul = when (downloadState) {
                    DownloadState.DOWNLOAD_COMPLETED -> {
                        videoRepositoryUseCase.updateDownloadVideoAsDownloaded(
                            downloadingVideo!!
                        )
                    }
                    DownloadState.IS_PAUSED -> {
                        videoRepositoryUseCase.updateAsPausedVideo(downloadingVideo!!)
                    }
                    DownloadState.HAS_ERROR -> {
                        videoRepositoryUseCase.updateAsErrorVideo(downloadingVideo!!)
                    }
                    else -> {
                        true
                    }
                }

                if (resul) {
                    videoRepositoryUseCase.getNextDownloadingVideo()?.let {

                        resetDownloadValues()

                        val command = if (it.downloadedBytes!!.equals(0)) {
                            DOWNLOAD_COMMAND_START
                        } else DOWNLOAD_COMMAND_RESUME

                        Logger.d("vidzyDownload","Next Video command is :   $command and its name is :   ${it.name}")

                        val downloadIntent =
                            Intent(applicationContext, DownloadForegroundService::class.java)
                        downloadIntent.putExtra(DOWNLOAD_COMMAND_KEY, command)
                        downloadIntent.putExtra(DOWNLOAD_VIDEO_MODEL_KEY, it)
                        startForegroundService(downloadIntent)
                    } ?: kotlin.run {
                        Logger.d("vidzyDownload","There is no next video !")
                        downloadingVideo = null
                        downloadJob?.dispose()
                        Logger.d("vidzyDownload","downloadJob is cancelled ?  , : ${downloadJob?.isDisposed}")
                        stopDownloadService()
                    }

                } else
                    downloadListener.onError(22, "Could not update model as downloaded !")
            }
        } catch (e: Exception) {
            Logger.d("vidzyDownload","file write Exception is :  ${e.message}")
        }
    }

    private fun resetDownloadValues() {
        offset = 0
        range = DOWNLOAD_RANGE
        resultArrays = byteArrayOf()
        downloadingVideo = null
    }

    private fun getDownloadedBytes(videoHash: String): ByteArray {
        return try {
            val file = File("${applicationContext.filesDir.path}/$videoHash")
            file.readBytes()
        } catch (e: java.lang.Exception) {
            byteArrayOf()
        }
    }

    private fun updateAsPausedVideo(video: Video) {
        CoroutineScope(Dispatchers.IO).launch {
            videoRepositoryUseCase.updateAsPausedVideo(video)
        }
    }

    private fun updateAsIsDownloadingVideo(video: Video) {
        CoroutineScope(Dispatchers.IO).launch {
            videoRepositoryUseCase.updateAsIsDownloadingVideo(video)
        }
    }

    private fun writeBytesToFile(fileOutput: String, bytes: ByteArray) {
        val saltOutFile = FileOutputStream(fileOutput, true)
        saltOutFile.write(bytes)
        saltOutFile.close()
    }
}