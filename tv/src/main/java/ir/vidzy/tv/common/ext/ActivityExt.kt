package ir.vidzy.tv.common.ext

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import ir.vidzy.tv.common.model.StoreConfig
import ir.vidzy.tv.common.model.StoreType

fun Activity.openUrlInBrowser(url: String) {
    try {
        val intent =
            Intent(Intent.ACTION_VIEW, url.toUri()).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        }
    } catch (e: Exception) {
    }
}

val storeConfigs =
    mapOf(
        StoreType.BAZAAR to
                StoreConfig(
                    packageNames = listOf("com.farsitel.bazaar.tv", "com.farsitel.bazaar"),
                    scheme = "bazaar://details?id=",
                    webUrl = { pkg -> "https://cafebazaar.ir/app/$pkg" },
                ),
        StoreType.MYKET to
                StoreConfig(
                    packageNames = listOf("ir.myket.tv", "ir.mservices.market"),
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
        val marketPackage =
            config.packageNames.firstOrNull {
                packageManager.getPackageInfo(it, 0)
                true
            }

        val intent =
            Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("${config.scheme}$packageName")
                marketPackage?.let(::setPackage)
            }

        startActivity(intent)
    } catch (_: Exception) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(config.webUrl(packageName))))
        } catch (_: Exception) {
            openUrlInBrowser(link)
        }
    }
}
