package ir.vidzy.app.exoDownloader

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.PRIORITY_MIN
import androidx.core.net.toUri
import com.google.android.exoplayer2.offline.DownloadRequest
import com.google.android.exoplayer2.offline.DownloadService
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.schedulers.Schedulers
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.downloader.AppApi
import ir.vidzy.app.downloader.AppFactory
import ir.vidzy.app.exoDownloader.DownloadConstants.DOWNLOAD_TIME_OUT
import ir.vidzy.app.exoDownloader.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.app.exoDownloader.DownloadConstants.DOWNLOAD_VIDEO_SIZE_KEY
import ir.vidzy.app.exoDownloader.DownloadConstants.LINK_NOT_FOUND
import ir.vidzy.app.exoDownloader.DownloadConstants.NOTHING_FETCH_DATA_ERROR_CODE
import ir.vidzy.app.exoDownloader.DownloadConstants.TOKEN_EXPIRED
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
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
    var range = 500000
    var resultArrays: ByteArray = byteArrayOf()
    var videoSize: Long = 0
    lateinit var videoModel: VideoModel

    lateinit var downloadListener: DownloadListener
    lateinit var notificationBuilder: NotificationCompat.Builder
    lateinit var downloadNotification: Notification

    @Inject
    lateinit var videoRepositoryUseCase: VideoRepositoryUseCase

    private var downloadRetryCounter = 0


    override fun onCreate() {
        super.onCreate()
        Logger.d("onCreate is called ")

        downloadListener = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d("onStartCommand is called ")

        intent?.let {

            videoSize = it.getLongExtra(DOWNLOAD_VIDEO_SIZE_KEY, 0)
            val videoLink = it.getStringExtra(DownloadConstants.DOWNLOAD_VIDEO_LINK_KEY)
            videoModel = it.getParcelableExtra<VideoModel>(DOWNLOAD_VIDEO_MODEL_KEY) as VideoModel

            notificationBuilder =
                ir.vidzy.app.notification.NotificationManager.getDownloadNotification(
                    applicationContext, NotificationModel(
                        NotificationType.ALERT,
                        12,
                        1,
                        "",
                        " ${videoModel.title} ",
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

            downloadVideoFile(applicationContext, videoLink!!, videoSize)
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("onBind is called ")
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.d("onDestroy is called ")
    }


    private fun downloadVideoFile(context: Context, progressiveLink: String, size: Long) {

        CoroutineScope(Dispatchers.IO).launch {

            val preferences = VidzyPreferences(
                context.getSharedPreferences(
                    "VidzyPreferences",
                    MODE_PRIVATE
                )
            )
            Logger.d("token is : ${preferences.userToken}")
            Logger.d("link is :   $progressiveLink")

            addVideo(
                Video(
                    videoModel.postId,
                    videoModel.entityId,
                    ProductType.Episode,
                    videoModel.title,
                    null,
                    0,
                    true,
                    videoModel.image,
                    true,
                    videoModel.videoHash,
                    videoModel.entityId.toString(),
                    false,
                    0, size, progressiveLink
                )
            )

            val api = AppFactory.getApi("http://sandbox-offline-stream.pod.ir:80/")



            getNewChunk(context, api, preferences, progressiveLink, size)
        }
    }

    private fun getNewChunk(
        context: Context,
        api: AppApi,
        preferences: VidzyPreferences,
        downloadLink: String,
        videoSize: Long
    ) {

        Logger.d("get file from $offset with range $range ")

        api.progressive(
            downloadLink,
            "$offset-$range",
            preferences.userToken
        )
            .subscribeOn(Schedulers.io())
            .observeOn(Schedulers.io())
            .subscribe(
                { response: ResponseBody ->

                    downloadRetryCounter = 0
                    resultArrays = resultArrays.plus(response.bytes())

                    Logger.d("resultArrays size  is : ${resultArrays.size}")

                    offset += range

                    downloadListener.onProgress(
                        videoModel,
                        (resultArrays.size.toFloat().div(videoSize) * 100).toInt()
                    )


                    if (offset >= videoSize) {
                        Logger.d("offset is bigger than downloadVideoSize and download is finished !")
                        saveFile(context)
                    } else if (offset + range >= videoSize) {
                        range = videoSize.toInt() - offset
                        Logger.d("new range is : $range")
                        getNewChunk(context, api, preferences, downloadLink, videoSize)
                    } else {
                        getNewChunk(context, api, preferences, downloadLink, videoSize)
                    }
                }
            ) { throwable: Throwable ->
                if (throwable is HttpException) {
                    val exception = throwable as HttpException
                    Logger.d("exception message is : ${exception.message()}")
                    Logger.d("exception code is : ${exception.code()}")
                    when (val code = throwable.code()) {
                        DownloadConstants.NOTHING_FETCH_DATA_ERROR_CODE -> {
                            if (downloadRetryCounter <= DownloadConstants.DOWNLOAD_TRY_AGAIN_MAX_COUNTER)
                                getNewChunk(context, api, preferences, downloadLink, videoSize)
                            else
                                downloadListener.onError(
                                    DownloadConstants.NOTHING_FETCH_DATA_ERROR_CODE,
                                    "دریافت ویدیو با مشکل مواجه شده است "
                                )
                        }
                        DownloadConstants.TOKEN_EXPIRED -> {
                            CoroutineScope(Dispatchers.IO).launch {
                                when (val result = videoRepositoryUseCase.refreshToken()) {
                                    is Result.Success -> {
                                        Logger.d("refreshTokenAndContinueDownloading Success , token is :  ${result.data}")
                                        getNewChunk(
                                            context,
                                            api,
                                            preferences,
                                            downloadLink,
                                            videoSize
                                        )
                                    }
                                    is Result.Error -> {
                                        Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                                        downloadListener.onError(
                                            DownloadConstants.TOKEN_EXPIRED,
                                            "token expired !! "
                                        )
                                    }
                                }
                            }
                        }
                        DownloadConstants.LINK_NOT_FOUND -> {
                            CoroutineScope(Dispatchers.IO).launch {
                                when (val result = videoRepositoryUseCase.downloadRequest(
                                    videoModel.entityId,
                                    240
                                )) {
                                    is Result.Success -> {

                                        val downloadLink = result.data.progressiveLink
                                        this@DownloadForegroundService.videoSize =
                                            result.data.size.toLong()

                                        getNewChunk(
                                            context,
                                            api,
                                            preferences,
                                            downloadLink,
                                            result.data.size.toLong()
                                        )
                                    }
                                    is Result.Error -> {
                                        Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                                        downloadListener.onError(
                                            DownloadConstants.LINK_NOT_FOUND,
                                            "لینک دانلود مورد نظر یافت نشد ! "
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Logger.d("exception is  not HttpException , message is : ${throwable.message}")
                }
            }
    }


    private fun saveFile(context: Context) {
        val file = File("${context.filesDir.path}/${videoModel.videoHash}")
        Logger.d("file write pass is :   ${context.filesDir.path} ")

        try {
            if (!file.exists()) {
                file.createNewFile()
                Logger.d("file write is created ! ")
            }
            val fos = FileOutputStream(file)
            fos.write(resultArrays)
            Logger.d("file write is written  ! ")
            fos.close()
            CoroutineScope(Dispatchers.IO).launch {
                val resul =
                    videoRepositoryUseCase.updateDownloadVideoAsDownloaded(
                        videoModel.entityId
                    )

                if (resul)
                    stopSelf()
                else
                    downloadListener.onError(22, "Could not update model as downloaded !")
            }
        } catch (e: Exception) {
            Logger.d("file write Exception is :  ${e.message}")
        }
    }

    override fun onError(errorCode: Int, errorMessage: String) {
        Logger.d("onError ,  errorCode is  :  $errorCode")
        Logger.d("onError ,  errorMessage is  :  $errorMessage")

        if (errorCode == LINK_NOT_FOUND || errorCode == NOTHING_FETCH_DATA_ERROR_CODE) {
            Toaster.message(applicationContext, errorMessage, Toast.LENGTH_LONG)
        }

        stopSelf()
    }

    override fun onDownloadCompleted(videoModel: VideoModel) {
        Logger.d("onDownloadCompleted , video model is :   ${videoModel.title}")
    }

    override fun onProgress(videoModel: VideoModel, downloadedPercent: Int) {
        Logger.d("onProgress , video model is :   ${videoModel.title} and downloadPercent is :   $downloadedPercent")

        ir.vidzy.app.notification.NotificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            videoSize,
            downloadedPercent * videoSize / 100
        )

        EventBus.getDefault()
            .post(EventBusModel(videoModel.title, downloadedPercent, videoModel.entityId))
    }

    private fun addVideo(video: Video) {
        CoroutineScope(Dispatchers.IO).launch {
            videoRepositoryUseCase.saveVideo(video)
        }
    }

    private fun refreshTokenAndContinueDownloading() {
        CoroutineScope(Dispatchers.IO).launch {
            when (val result = videoRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    Logger.d("refreshTokenAndContinueDownloading Success , token is :  ${result.data}")
                    DownloadUtil.getDataSource()?.dataSource?.setTokenAndContinue(result.data)
                }
                is Result.Error -> {
                    Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                }
            }
        }
    }

    private fun getDownloadDetail(entityId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            when (val result = videoRepositoryUseCase.downloadRequest(
                entityId,
                240
            )) {
                is Result.Success -> {

                    val url = result.data.progressiveLink
                    val videoSize = result.data.size

                    val downloadRequest =
                        DownloadRequest.Builder(
                            "${entityId} *_* ${ExoplayerDownloadService.videoEntity!!.title} *_* ${ExoplayerDownloadService.videoEntity!!.image} *_* $videoSize *_* $url",
                            url.toUri()
                        )
                }
                is Result.Error -> {
                    Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                }
            }
        }
    }

    private suspend fun updateDownloadVideoAsDownloaded(entityId: Long) {
        CoroutineScope(Dispatchers.IO).async {
            videoRepositoryUseCase.updateDownloadVideoAsDownloaded(entityId)
        }
    }

}