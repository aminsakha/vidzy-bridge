package ir.vidzy.app.view.activity.api_log.ui.apiLogDetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.view.activity.api_log.util.prettyPrintJson
import ir.vidzy.data.util.ApiMonitorInterceptor
import ir.vidzy.domain.model.ApiRequest
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class ApiLogDetailsViewModel
@Inject
constructor(
    private val apiMonitorInterceptor: ApiMonitorInterceptor,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val logId: String? = savedStateHandle["logId"]

    data class State(
        val log: ApiRequest? = null,
        val searchText: String = "",
        val prettyRequestBody: String = "",
        val prettyResponseBody: String = "",
    )

    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    init {
        val foundLog = apiMonitorInterceptor.requests.find { it.id == logId }
        _state.update {
            it.copy(
                log = foundLog,
                prettyRequestBody = foundLog?.body.prettyPrintJson(),
                prettyResponseBody = foundLog?.response?.body.prettyPrintJson(),
            )
        }
    }

    fun onSearchTextChanged(text: String) {
        _state.update { it.copy(searchText = text) }
    }
}
