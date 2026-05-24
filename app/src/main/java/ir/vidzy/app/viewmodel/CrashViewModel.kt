package ir.vidzy.app.viewmodel

import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.domain.usecase.general.ReportCrashUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CrashViewModel @Inject constructor(private val reportCrashUseCase: ReportCrashUseCase) :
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
            Logger.d("send crash's data to the server")
            reportCrashUseCase(
                title,
                stacktrace,
                appVersion,
                androidVersion,
                deviceModel,
                deviceBrand
            )
        }
    }


}
