package ir.vidzy.app.helper

import android.content.Context
import com.downloader.Progress

interface IDownloadHelper {

    fun onStartOrResumeListener()

    fun onPauseListener()

    fun onCancelListener()

    fun onProgressListener(progress: Progress)

    fun onDownloadComplete(context:Context)

    fun onError()
}