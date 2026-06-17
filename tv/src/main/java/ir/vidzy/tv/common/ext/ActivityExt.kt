package ir.vidzy.tv.common.ext

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import ir.kidzy.logger.Logger
import ir.vidzy.tv.common.model.StoreConfig
import ir.vidzy.tv.common.model.StoreType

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

private val storeConfigs =
  mapOf(
    StoreType.BAZAAR to
      StoreConfig(
        packageName = "com.farsitel.bazaar.tv",
        scheme = "bazaar://details?id=",
        webUrl = { pkg -> "https://cafebazaar.ir/app/$pkg" },
      ),
    StoreType.MYKET to
      StoreConfig(
        packageName = "ir.myket.tv",
        scheme = "myket://details?id=",
        webUrl = { pkg -> "https://myket.ir/app/$pkg" },
      ),
  )

fun Activity.openAppPageInMarket(packageName: String, link: String, storeType: StoreType) {
  val config =
    storeConfigs[storeType]
      ?: run {
        openUrlInBrowser(link)
        return
      }

  try {
    val intent =
      Intent(Intent.ACTION_VIEW).apply {
        data = Uri.parse("${config.scheme}$packageName")
        setPackage(config.packageName)
      }
    startActivity(intent)
  } catch (e: Exception) {
    try {
      val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(config.webUrl(packageName)))
      startActivity(webIntent)
    } catch (_: Exception) {
      openUrlInBrowser(link)
    }
  }
}
