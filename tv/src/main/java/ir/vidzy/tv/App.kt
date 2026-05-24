package ir.vidzy.tv

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import ir.vidzy.data.datasource.local.EnvironmentLocalDataSource
import ir.vidzy.data.runtime.RuntimeConfig
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    @Inject lateinit var environmentLocalDataSource: EnvironmentLocalDataSource

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        RuntimeConfig.initialize(environmentLocalDataSource)
    }
}
