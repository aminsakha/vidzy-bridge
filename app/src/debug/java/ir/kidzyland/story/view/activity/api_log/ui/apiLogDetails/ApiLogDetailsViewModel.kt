package ir.kidzyland.story.view.activity.api_log.ui.apiLogDetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.util.ApiMonitorInterceptor
import ir.kidzyland.story.view.activity.api_log.ui.model.ApiLogRowModel
import ir.kidzyland.story.view.activity.api_log.ui.model.toApiLogRowModel
import ir.kidzyland.story.view.activity.api_log.util.prettyPrintJson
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
        val log: ApiLogRowModel? = null,
        val searchText: String = "",
        val prettyRequestBody: String = "",
        val prettyResponseBody: String = "",
    )

    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    init {
        val foundLog = apiMonitorInterceptor.requests.find { it.id == logId }?.toApiLogRowModel()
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
