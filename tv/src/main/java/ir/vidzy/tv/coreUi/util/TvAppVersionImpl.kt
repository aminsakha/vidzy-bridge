package ir.vidzy.tv.coreUi.util

import ir.kidzyland.core.ui.util.AppVersionProvider
import ir.vidzy.app.tv.BuildConfig
import javax.inject.Inject

class TvAppVersionImpl @Inject constructor() : AppVersionProvider {
    override fun getVersion(): String = BuildConfig.VERSION_NAME
}
