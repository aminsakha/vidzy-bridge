package ir.vidzy.app

import androidx.multidex.MultiDexApplication
import com.orhanobut.logger.AndroidLogAdapter
import com.orhanobut.logger.FormatStrategy
import com.orhanobut.logger.Logger
import com.orhanobut.logger.PrettyFormatStrategy
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.beryukhov.reactivenetwork.ReactiveNetwork

@HiltAndroidApp
class VidzyApp : MultiDexApplication() {

    companion object {
        var isApplicationUp = false
        var hasInternetConnection = true
    }

    override fun onCreate() {
        super.onCreate()

        //observe network connectivity
        ReactiveNetwork().observeNetworkConnectivity(this).onEach { connection ->
            hasInternetConnection = connection.available
            Logger.d("Has connection ? -> ${connection.available}")
        }.launchIn(CoroutineScope(Dispatchers.Default))

        // logging
        initLogger()
    }

    private fun initLogger() {
        val formatStrategy: FormatStrategy = PrettyFormatStrategy.newBuilder()
            .showThreadInfo(false)
            .methodOffset(7)
            .tag("Vidzy")
            .build()

        Logger.addLogAdapter(AndroidLogAdapter(formatStrategy))
    }


}