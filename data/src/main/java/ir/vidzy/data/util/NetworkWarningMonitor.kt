package ir.vidzy.data.util

import android.content.*
import android.net.*
import android.os.*
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.vidzy.domain.util.INetworkWarningMonitor
import ir.vidzy.domain.util.NetworkWarning
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.EventListener
import java.io.IOException
import java.lang.Runnable
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkWarningMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) : INetworkWarningMonitor {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(Dispatchers.Main.immediate)
    private val warningEvents = MutableSharedFlow<NetworkWarning>()
    override val warnings = warningEvents.asSharedFlow()
    private var lastWarningAt: Long? = null

    private var started = false
    private var network: Network? = null
    private var offline = false
    private val onOffline = Runnable { emitWarning(NetworkWarning.OFFLINE) }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            handler.post {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) updateNetwork(network)
                else readDefaultNetwork()
            }
        }

        override fun onLost(network: Network) {
            handler.post {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) readDefaultNetwork()
                else if (this@NetworkWarningMonitor.network == network) readDefaultNetwork(exclude = network)
            }
        }
    }

    override fun start() {
        if (started || connectivity == null) return
        started = true
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivity.registerDefaultNetworkCallback(networkCallback)
            } else {
                registerMarshmallowCallbacks(connectivity)
            }
            readDefaultNetwork()
        } catch (exception: RuntimeException) {
            Log.w("NetworkWarningMonitor", "Unable to start connectivity observation", exception)
        }
    }

    @Suppress("DEPRECATION")
    private fun registerMarshmallowCallbacks(manager: ConnectivityManager) {
        manager.registerNetworkCallback(
            NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build(),
            networkCallback,
        )
        // The default route can change while both networks remain available.
        context.registerReceiver(
            object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) = readDefaultNetwork()
            },
            IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION),
        )
    }

    private fun readDefaultNetwork(exclude: Network? = null) =
        updateNetwork(connectivity?.activeNetwork?.takeUnless { it == exclude })

    private fun updateNetwork(current: Network?) {
        network = current
        val isOffline = current == null
        if (offline == isOffline) return
        offline = isOffline
        if (offline) handler.postDelayed(onOffline, OFFLINE_DELAY_MS)
        else handler.removeCallbacks(onOffline)
    }

    override fun reportWeakPlayback() = emitWarning(NetworkWarning.LOW_BANDWIDTH)

    internal fun emitWarning(warning: NetworkWarning) {
        scope.launch {
            val now = SystemClock.elapsedRealtime()
            if (warningEvents.subscriptionCount.value == 0 ||
                lastWarningAt?.let { now - it < WARNING_COOLDOWN_MS } == true
            ) return@launch

            lastWarningAt = now
            warningEvents.emit(warning)
        }
    }

    private companion object {
        const val OFFLINE_DELAY_MS = 5_000L
        const val WARNING_COOLDOWN_MS = 30_000L
    }
}

internal class SlowRequestListener(
    private val call: Call,
    private val monitor: NetworkWarningMonitor,
) : EventListener() {
    private val finished = AtomicBoolean()
    private val onSlowRequest = Runnable {
        if (!finished.get() && !call.isCanceled()) {
            monitor.emitWarning(NetworkWarning.SLOW_REQUEST)
        }
    }

    override fun callStart(call: Call) {
        handler.postDelayed(onSlowRequest, SLOW_REQUEST_DELAY_MS)
        if (finished.get()) handler.removeCallbacks(onSlowRequest)
    }

    override fun callEnd(call: Call) = finish()
    override fun callFailed(call: Call, ioe: IOException) = finish()
    override fun canceled(call: Call) = finish()

    private fun finish() {
        if (!finished.compareAndSet(false, true)) return
        handler.removeCallbacks(onSlowRequest)
    }

    companion object {
        private const val SLOW_REQUEST_DELAY_MS = 10_000L
        private val handler = Handler(Looper.getMainLooper())
        private val backgroundPaths = listOf(
            "/api/client-message",
            "/api/v2/product/watch-progress",
            "/api/account/refreshToken",
            "/api/content/getBanners",
        )

        fun factory(monitor: NetworkWarningMonitor) = Factory { call ->
            val url = call.request().url
            val background = url.host == "api.ipify.org" || url.host == "api.ipbase.com" ||
                backgroundPaths.any(url.encodedPath::endsWith)
            if (background) NONE else SlowRequestListener(call, monitor)
        }
    }
}
