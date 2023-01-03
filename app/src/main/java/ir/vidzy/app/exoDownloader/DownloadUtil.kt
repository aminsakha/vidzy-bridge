package ir.vidzy.app.exoDownloader

import android.content.Context
import com.google.android.exoplayer2.database.DatabaseProvider
import com.google.android.exoplayer2.database.StandaloneDatabaseProvider
import com.google.android.exoplayer2.offline.DownloadManager
import com.google.android.exoplayer2.upstream.DefaultDataSource
import com.google.android.exoplayer2.upstream.cache.NoOpCacheEvictor
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import ir.vidzy.app.downloader.BaseCustomDataSource
import ir.vidzy.app.downloader.CustomProgressiveDataSource
import ir.vidzy.app.downloader.EventListenerImp
import ir.vidzy.app.downloader.ProgressiveSourceHelper
import ir.vidzy.app.view.activity.SingleVideoActivity
import java.io.File
import java.util.concurrent.Executor

object DownloadUtil {

    private val DOWNLOAD_CONTENT_DIRECTORY = "downloads"


    private var downloadCache: SimpleCache? = null
    private var databaseProvider: DatabaseProvider? = null
    private var downloadManager: DownloadManager? = null

    var dataSourceFactory: CustomProgressiveDataSource.Factory? = null

    fun getDownloadManager(
        context: Context,
        token: String,
        dataSourceListener: BaseCustomDataSource.DataSourceListener?
    ): DownloadManager {

        downloadManager?.let {
            return it
        } ?: kotlin.run {

            createCache(context)

            // Create a factory for reading the data from the network.
            dataSourceFactory = CustomProgressiveDataSource.Factory(
                token,
                ExoplayerDownloadService.progressiveLink,
                ExoplayerDownloadService.fileSize!!,
                dataSourceListener
            )



/*            val SERVER_ADDRESS_PRODUCTION = "http://offline-stream.pod.ir:80/"
            val SERVER_ADDRESS_SANDBOX = "http://sandbox-offline-stream.pod.ir"

            val dataSourceFactory = ProgressiveSourceHelper.Factory(
                SERVER_ADDRESS_PRODUCTION
            )
                .setListener(null)
                .setToken(token)
                .setListener(eventListenerImp)
                .createProgressiveDataSource()
                .buildDataSourceFactory(SingleVideoActivity.fileSize!!)*/


            // Choose an executor for downloading data. Using Runnable::run will cause each download task to
            // download data on its own thread. Passing an executor that uses multiple threads will speed up
            // download tasks that can be split into smaller parts for parallel execution. Applications that
            // already have an executor for background downloads may wish to reuse their existing executor.

            val downloadExecutor = Executor { obj: Runnable -> obj.run() }

            // Create the download manager.
            downloadManager = DownloadManager(
                context,
                databaseProvider!!,
                downloadCache!!,
                dataSourceFactory!!,
                downloadExecutor
            )


            downloadManager!!.setMaxParallelDownloads(1)

            return downloadManager!!
        }
    }

    fun getDownloadManagerInstance(): DownloadManager? {
        return downloadManager
    }


    private fun createCache(context: Context) {
        databaseProvider = StandaloneDatabaseProvider(context)
        if (downloadCache==null) {
            downloadCache = SimpleCache(
                getDownloadDirectory(context)!!,
                NoOpCacheEvictor(),
                databaseProvider!!
            )
        }
    }

    public fun getDownloadCache(context: Context): SimpleCache {
        return downloadCache?.let {
            it
        } ?: kotlin.run {
            createCache(context)
            downloadCache!!
        }
    }


    @Synchronized
    private fun getDownloadDirectory(context: Context): File? {
        var downloadDirectory =
            context.getExternalFilesDir( /* type= */null)
        if (downloadDirectory == null) {
            downloadDirectory =
                context.filesDir
        }
        return downloadDirectory
    }

    fun getDataSource(): CustomProgressiveDataSource.Factory? {
        return dataSourceFactory
    }
}



