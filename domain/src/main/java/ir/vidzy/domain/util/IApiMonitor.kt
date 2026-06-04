package ir.vidzy.domain.util

import ir.vidzy.domain.model.ApiRequest
import kotlinx.coroutines.flow.StateFlow

interface IApiMonitor {
    val requestsFlow: StateFlow<List<ApiRequest>>

    fun clear()
}
