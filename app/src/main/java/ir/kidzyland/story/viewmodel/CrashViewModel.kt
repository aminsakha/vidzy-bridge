package ir.kidzyland.story.viewmodel

import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.base_info.ReportCrashUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.view.utils.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CrashViewModel @Inject constructor(
    private val reportCrashUseCase: ReportCrashUseCase,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    fun setCrashData(title: String, stacktrace: String) {
        reportCrash(
            title, stacktrace,
            BuildConfig.VERSION_NAME,
            Build.VERSION.SDK_INT,
            Build.MODEL,
            Build.BRAND
        )

    }

    private fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            AppLog.d("send crash's data to the server")
            reportCrashUseCase(
                title = title,
                stacktrace = stacktrace,
                appVersion = appVersion,
                androidVersion = androidVersion,
                deviceModel = deviceModel,
                deviceBrand = deviceBrand
            )
        }
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}