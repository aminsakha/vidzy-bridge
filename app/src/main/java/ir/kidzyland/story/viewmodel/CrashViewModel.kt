package ir.kidzyland.story.viewmodel

import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.base_info.ReportCrashUseCase
import ir.kidzyland.story.BuildConfig
import javax.inject.Inject
import kotlinx.coroutines.*

@HiltViewModel
class CrashViewModel @Inject constructor(private val reportCrashUseCase: ReportCrashUseCase) :
    BaseViewModel() {

    fun setCrashData(title: String, stacktrace: String) {
        reportCrash(
            title,
            stacktrace,
            BuildConfig.VERSION_NAME,
            Build.VERSION.SDK_INT,
            Build.MODEL,
            Build.BRAND,
        )
    }

    private fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            reportCrashUseCase(
                title = title,
                stacktrace = stacktrace,
                appVersion = appVersion,
                androidVersion = androidVersion,
                deviceModel = deviceModel,
                deviceBrand = deviceBrand,
            )
        }
    }
}
