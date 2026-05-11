package ir.vidzy.app.util

import ir.kidzyland.core.ui.util.AppVersionProvider
import ir.vidzy.app.BuildConfig
import javax.inject.Inject

class AppVersionProviderImpl @Inject constructor() : AppVersionProvider {
    override fun getVersion(): String = BuildConfig.VERSION_NAME
}
