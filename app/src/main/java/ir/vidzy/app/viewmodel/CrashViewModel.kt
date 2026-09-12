package ir.vidzy.app.viewmodel

import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.model.ClientMessageType
import ir.vidzy.domain.usecase.general.ReportClientMessageUseCase
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class CrashViewModel @Inject constructor(
    private val reportClientMessageUseCase: ReportClientMessageUseCase,
) :
    BaseViewModel() {

    fun setCrashData(title: String, stacktrace: String) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            reportClientMessageUseCase(
                type = ClientMessageType.AppCrash,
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
