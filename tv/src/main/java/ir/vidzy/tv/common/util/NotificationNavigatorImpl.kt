package ir.vidzy.tv.common.util

import android.content.Context
import android.content.Intent
import ir.vidzy.downloader.util.NotificationNavigator
import ir.vidzy.tv.mainActivity.MainActivity
import javax.inject.Inject

class NotificationNavigatorImpl @Inject constructor() : NotificationNavigator {
    override fun openDownloadPage(context: Context): Intent {
        return Intent(context, MainActivity::class.java)
    }

    override fun openSplashPage(context: Context): Intent {
        return Intent(context, MainActivity::class.java)
    }
}
