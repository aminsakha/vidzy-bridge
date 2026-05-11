package ir.kidzyland.core.ui.util

import android.content.Context
import android.content.Intent

interface NotificationNavigator {
    fun openDownloadPage(context: Context): Intent

    fun openSplashPage(context: Context): Intent
}
