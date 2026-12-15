package ir.vidzy.domain.util

import kotlinx.coroutines.flow.SharedFlow

enum class NetworkWarning { OFFLINE, LOW_BANDWIDTH, SLOW_REQUEST }

interface INetworkWarningMonitor {
    val warnings: SharedFlow<NetworkWarning>

    fun start()
    fun reportWeakPlayback()
}
