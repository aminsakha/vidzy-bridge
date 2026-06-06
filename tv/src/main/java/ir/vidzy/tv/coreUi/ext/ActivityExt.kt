package ir.vidzy.tv.coreUi.ext

import android.app.Activity
import android.content.Intent
import androidx.core.net.toUri
import ir.kidzy.logger.Logger

fun Activity.openUrlInBrowser(url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        startActivity(intent)
    } catch (e: Exception) {
        Logger.e(exception = e)
    }
}
