package ir.vidzy.tv.common.ext

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.core.net.toUri
import ir.kidzy.logger.Logger
import ir.vidzy.app.tv.BuildConfig

fun Activity.openUrlInBrowser(url: String) {
  try {
    val intent =
      Intent(Intent.ACTION_VIEW, url.toUri()).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

    if (intent.resolveActivity(packageManager) != null) {
      startActivity(intent)
    }
  } catch (e: Exception) {
    Logger.e(exception = e)
  }
}

fun Activity.openAppPageInMarket(url: String) {
  try {
    openUrlInBrowser(url)
  } catch (e: ActivityNotFoundException) {
    val marketUrl = "http://cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}"
    openUrlInBrowser(marketUrl)
  }
}
