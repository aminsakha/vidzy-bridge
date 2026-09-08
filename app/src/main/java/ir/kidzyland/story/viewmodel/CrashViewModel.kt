package ir.kidzyland.story.viewmodel

import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.base_info.ReportClientMessageUseCase
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class CrashViewModel
@Inject
constructor(private val reportClientMessageUseCase: ReportClientMessageUseCase) : BaseViewModel() {

    fun setCrashData(title: String, stacktrace: String) {
        reportCrash(title, stacktrace)
    }

    private fun reportCrash(title: String, stacktrace: String) {
        CoroutineScope(Dispatchers.IO).launch {
            reportClientMessageUseCase(
                type = ReportClientMessageUseCase.APP_CRASH,
                metadata =
                    mapOf(
                        "exception_message" to title,
                        "stacktrace" to stacktrace,
                        "is_fatal" to true,
                        "device_architecture" to Build.SUPPORTED_ABIS.firstOrNull(),
                    ),
            )
        }
    }
}
