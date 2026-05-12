package ir.vidzy.tv.coreUi.util

import android.content.Context
import android.content.Intent
import ir.kidzyland.core.ui.util.NotificationNavigator
import ir.vidzy.tv.MainActivity
import javax.inject.Inject

class NotificationNavigatorImpl @Inject constructor() : NotificationNavigator {
    override fun openDownloadPage(context: Context): Intent {
        return Intent(context, MainActivity::class.java)
    }

    override fun openSplashPage(context: Context): Intent {
        return Intent(context, MainActivity::class.java)
    }
}
