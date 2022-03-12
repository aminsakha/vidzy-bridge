package ir.kidzyland.story

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import ir.kidzy.logger.Logger
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.getImageSizeBaseOnDensity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.beryukhov.reactivenetwork.ReactiveNetwork

@HiltAndroidApp
class App : Application() {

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

        FirebaseMessaging.getInstance().subscribeToTopic("KidzyStory")

    }

}