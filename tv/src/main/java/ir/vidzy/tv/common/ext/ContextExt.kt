package ir.vidzy.tv.common.ext

import android.content.Context
import android.content.Intent
import android.net.Uri
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.tv.common.model.StoreType

fun Context.getAvailableStore(): StoreType {

  val bazaarIntent =
    Intent(Intent.ACTION_VIEW, Uri.parse("bazaar://details?id=${BuildConfig.APPLICATION_ID}"))
      .setPackage("com.farsitel.bazaar.tv")

  if (bazaarIntent.resolveActivity(packageManager) != null) {
    return StoreType.BAZAAR
  }

  val myketIntent =
    Intent(Intent.ACTION_VIEW, Uri.parse("myket://details?id=${BuildConfig.APPLICATION_ID}"))
      .setPackage("ir.myket.tv")

  if (myketIntent.resolveActivity(packageManager) != null) {
    return StoreType.MYKET
  }

  return StoreType.DIRECT_INSTALL
}
