package ir.kidzyland.data.util

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkInfo
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.lifecycle.LiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.net.InetAddress
import java.net.UnknownHostException

object CheckConnectivityUtil {


    private var hasInternet: Boolean = true
    private var hasConnection: Boolean = true

    /**
     * This method have to use in application class.
     * Don't forget to initialize class using this method
     * @param context use application context if you want to observe Internet connection in whole application
     */
    fun initialize(context: Context): CheckConnectivityUtil {
        val connectionLiveData = ConnectionLiveData(context)
        val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        connectionLiveData.observeForever { hasConnection ->
            Log.d("CheckConnectivityModule", "hasConnection :  $hasConnection")
            this.hasConnection = hasConnection

            coroutineScope.launch {
                hasInternet = if (hasConnection) {
                    googlePingTest() || internetConnectionAvailable(1000)
                } else {
                    false
                }
                Log.d("CheckConnectivityModule", "hasInternet : $hasInternet")
            }
        }
        return this
    }

    /**
     * This method return Internet connection state.
     * @return This returns connectivity state.
     * The return type is enum class
     */
    fun checkHasConnectionAndInternet(): ConnectivityState {
        return if (!hasConnection) {
            ConnectivityState.NOCONNECTION
        } else {
            if (hasInternet)
                ConnectivityState.HASINTERNET
            else
                ConnectivityState.NOINTERNET
        }
    }


    class ConnectionLiveData(val context: Context) : LiveData<Boolean>() {

        private var intentFilter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        private var connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        private lateinit var networkCallback: NetworkCallback

        init {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                networkCallback = NetworkCallback(this)
            }
        }

        @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
        override fun onActive() {
            super.onActive()
            updateConnection()
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.N -> connectivityManager.registerDefaultNetworkCallback(
                    networkCallback
                )

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP -> {
                    val builder = NetworkRequest.Builder()
                        .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR).addTransportType(
                            NetworkCapabilities.TRANSPORT_WIFI
                        )
                    connectivityManager.registerNetworkCallback(builder.build(), networkCallback)
                }

                else -> {
                    context.registerReceiver(networkReceiver, intentFilter)
                }
            }
        }

        override fun onInactive() {
            super.onInactive()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                connectivityManager.unregisterNetworkCallback(networkCallback)
            } else {
                context.unregisterReceiver(networkReceiver)
            }
        }


        private val networkReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                updateConnection()
            }
        }

        @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
        fun updateConnection() {
            val activeNetwork: NetworkInfo? = connectivityManager.activeNetworkInfo
            postValue(activeNetwork?.isConnectedOrConnecting == true)
        }

        @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
        class NetworkCallback(val liveData: ConnectionLiveData) :
            ConnectivityManager.NetworkCallback() {


            override fun onAvailable(network: Network) {
                liveData.postValue(true)
            }

            override fun onLost(network: Network) {
                liveData.postValue(false)
            }
        }
    }

    private fun googlePingTest(): Boolean {
        val runtime = Runtime.getRuntime();
        return try {
            val mIpAddrProcess = runtime.exec("/system/bin/ping -c 1 8.8.8.8")
            val mExitValue = mIpAddrProcess.waitFor()
            mExitValue == 0
        } catch (e: Exception) {
            hasConnection
        }
    }

    enum class ConnectivityState {
        NOCONNECTION, HASINTERNET, NOINTERNET
    }

    private suspend fun internetConnectionAvailable(timeOut: Int): Boolean {
        return try {
            withTimeout(timeOut.toLong()) {
                try {
                    val inetAddress = InetAddress.getByName("radar.arvancloud.ir")
                    inetAddress.hostAddress?.isNotEmpty() == true
                } catch (e: UnknownHostException) {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }
    }
}