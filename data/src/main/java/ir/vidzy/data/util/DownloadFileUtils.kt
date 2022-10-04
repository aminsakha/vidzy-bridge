package ir.vidzy.data.util

import android.content.Context
import com.downloader.PRDownloader
import com.downloader.PRDownloaderConfig


fun initializeDownloader(context: Context) {
    // Enabling database for resume support even after the application is killed:
    // Setting timeout globally for the download network requests:
    val config = PRDownloaderConfig.newBuilder()
        .setDatabaseEnabled(true)
        .setReadTimeout(30000)
        .setConnectTimeout(30000)
        .build()
    PRDownloader.initialize(context, config)
}

