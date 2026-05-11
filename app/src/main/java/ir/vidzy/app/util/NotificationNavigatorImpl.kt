package ir.vidzy.app.util

import android.content.Context
import android.content.Intent
import ir.kidzyland.core.ui.util.NotificationNavigator
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.activity.SplashActivity
import javax.inject.Inject

class NotificationNavigatorImpl @Inject constructor() : NotificationNavigator {
    override fun openDownloadPage(context: Context): Intent {
        return MainActivity.createDownloadPageIntent(context)
    }

    override fun openSplashPage(context: Context): Intent {
        return Intent(context, SplashActivity::class.java)
    }
}
