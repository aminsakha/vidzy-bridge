package ir.vidzy.app.util

import ir.vidzy.app.BuildConfig
import ir.vidzy.downloader.util.AppVersionProvider
import javax.inject.Inject

class AppVersionProviderImpl @Inject constructor() : AppVersionProvider {
    override fun getVersion(): String = BuildConfig.VERSION_NAME
}
