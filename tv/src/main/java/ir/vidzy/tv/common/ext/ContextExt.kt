package ir.vidzy.tv.common.ext

import android.content.Context
import android.content.Intent
import android.net.Uri
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.tv.common.model.StoreType

fun Context.getAvailableStore(): StoreType {

    storeConfigs[StoreType.BAZAAR]?.packageNames?.forEach { packageName ->
        val intent =
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("bazaar://details?id=${BuildConfig.APPLICATION_ID}"),
            )
                .setPackage(packageName)

        if (intent.resolveActivity(packageManager) != null) {
            return StoreType.BAZAAR
        }
    }

    storeConfigs[StoreType.MYKET]?.packageNames?.forEach { packageName ->
        val intent =
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("myket://details?id=${BuildConfig.APPLICATION_ID}"),
            )
                .setPackage(packageName)

        if (intent.resolveActivity(packageManager) != null) {
            return StoreType.MYKET
        }
    }

    return StoreType.DIRECT_INSTALL
}
