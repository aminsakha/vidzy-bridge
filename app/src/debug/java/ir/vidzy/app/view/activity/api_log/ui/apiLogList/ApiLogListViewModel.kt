package ir.vidzy.app.view.activity.api_log.ui.apiLogList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.view.activity.api_log.ui.model.ApiLogRowModel
import ir.vidzy.app.view.activity.api_log.ui.model.ApiSearchType
import ir.vidzy.app.view.activity.api_log.ui.model.toApiLogRowModel
import ir.vidzy.data.util.ApiMonitorInterceptor
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ApiLogListViewModel
@Inject
constructor(private val apiMonitorInterceptor: ApiMonitorInterceptor) : ViewModel() {

    val searchQuery = MutableStateFlow("")
    val searchType = MutableStateFlow(ApiSearchType.Url)

    val logs: StateFlow<ImmutableList<ApiLogRowModel>> =
        combine(apiMonitorInterceptor.requestsFlow, searchQuery, searchType) { logs, query, type ->
                logs
                    .reversed()
                    .filter { log ->
                        if (query.isEmpty()) true
                        else {
                            when (type) {
                                ApiSearchType.Url -> log.url.contains(query, ignoreCase = true)
                                ApiSearchType.Method ->
                                    log.method.contains(query, ignoreCase = true)
                                ApiSearchType.StatusCode ->
                                    log.response.statusCode.toString().contains(query)

                                ApiSearchType.RequestBody ->
                                    log.body?.contains(query, ignoreCase = true) == true

                                ApiSearchType.ResponseBody ->
                                    log.response.body?.contains(query, ignoreCase = true) == true

                                ApiSearchType.RequestHeader ->
                                    log.headers.toString().contains(query, ignoreCase = true)

                                ApiSearchType.ResponseHeader ->
                                    log.response.headers
                                        .toString()
                                        .contains(query, ignoreCase = true)
                            }
                        }
                    }
                    .map { it.toApiLogRowModel() }
                    .toImmutableList()
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), persistentListOf())

    fun clearLogs() {
        apiMonitorInterceptor.clear()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSearchTypeChange(type: ApiSearchType) {
        searchType.value = type
    }
}
