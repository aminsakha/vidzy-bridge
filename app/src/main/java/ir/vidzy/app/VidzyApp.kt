package ir.vidzy.app

import androidx.multidex.MultiDexApplication
import dagger.hilt.android.HiltAndroidApp
import ir.kidzy.logger.Logger
import ir.vidzy.app.util.extension.ImageSize
import ir.vidzy.app.util.extension.getImageSizeBaseOnDensity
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

        var imageSize = ImageSize.ACTUAL
    }

    override fun onCreate() {
        super.onCreate()

        imageSize = getImageSizeBaseOnDensity(this)

        //observe network connectivity
        ReactiveNetwork().observeNetworkConnectivity(this).onEach { connection ->
            hasInternetConnection = connection.available
            Logger.d("Has connection ? -> ${connection.available}")
        }.launchIn(CoroutineScope(Dispatchers.Default))
    }


}