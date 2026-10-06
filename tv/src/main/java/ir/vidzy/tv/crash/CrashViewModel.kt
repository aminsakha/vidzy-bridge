package ir.vidzy.tv.crash

import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.model.ClientMessageType
import ir.vidzy.domain.usecase.general.ReportClientMessageUseCase
import ir.vidzy.tv.common.viewModel.BaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CrashViewModel @Inject constructor(
    private val reportClientMessageUseCase: ReportClientMessageUseCase,
) : BaseViewModel<CrashViewModel.State, CrashViewModel.Event>(State()) {

    data class State(
        val isLoading: Boolean = false
    )

    sealed interface Event {
        data object NavToSplash : Event
        data object CloseApp : Event
    }

    fun onConfirmClick() {
        sendEvent(Event.NavToSplash)
    }

    fun onDeniedClick() {
        sendEvent(Event.CloseApp)
    }

    fun setCrashData(title: String, stacktrace: String) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            reportClientMessageUseCase(
                type = ClientMessageType.TvCrash,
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