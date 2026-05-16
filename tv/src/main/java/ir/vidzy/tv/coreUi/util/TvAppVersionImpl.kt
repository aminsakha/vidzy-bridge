package ir.vidzy.tv.coreUi.util

import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.downloader.util.AppVersionProvider
import javax.inject.Inject

class TvAppVersionImpl @Inject constructor() : AppVersionProvider {
    override fun getVersion(): String = BuildConfig.VERSION_NAME
}
