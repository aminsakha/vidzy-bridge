package ir.kidzyland.story.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

internal enum class NetworkType {
    Vpn,
    Wifi,
    Cellular,
    Ethernet,
    Other,
    None,
}

internal fun Context.getNetworkType(): NetworkType? = runCatching {
    val connectivityManager = getSystemService(ConnectivityManager::class.java)
    val network = connectivityManager.activeNetwork ?: return@runCatching NetworkType.None
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return@runCatching null
    when {
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkType.Vpn
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.Wifi
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.Cellular
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.Ethernet
        else -> NetworkType.Other
    }
}.getOrNull()
