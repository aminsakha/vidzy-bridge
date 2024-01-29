package ir.kidzyland.story.viewmodel

import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.CrashRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CrashViewModel @Inject constructor(
    private val crashRepositoryUseCase: CrashRepositoryUseCase,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    fun setCrashData(title: String, stacktrace: String) {
        reportCrash(
            title, stacktrace,
            BuildConfig.VERSION_NAME,
            Build.VERSION.SDK_INT.toString(),
            Build.MODEL,
            Build.BRAND
        )

    }

    private fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String?,
        androidVersion: String?,
        deviceModel: String?,
        deviceBrand: String?
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            Logger.d("send crash's data to the server")
            crashRepositoryUseCase.reportCrash(
                title,
                stacktrace,
                appVersion,
                androidVersion,
                deviceModel,
                deviceBrand
            )
        }
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}