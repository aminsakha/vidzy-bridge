package ir.vidzy.tv

import android.app.Application
import com.example.checkconnectivity.CheckConnectivityModule
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.runtime.EnvironmentType
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.tv.coreUi.env.VidzyEnvironmentProduction
import ir.vidzy.tv.coreUi.env.VidzyEnvironmentSandbox
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    @Inject
    lateinit var vidzyPreferences: VidzyPreferences

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        CheckConnectivityModule.initialize(applicationContext)

        RuntimeConfig.initialize(
            context = this,
            preferences = vidzyPreferences,
            productionEnv = VidzyEnvironmentProduction(BuildConfig.MARKET_PAGE),
            sandboxEnv = VidzyEnvironmentSandbox(BuildConfig.MARKET_PAGE),
            defaultEnvironment = EnvironmentType.PRODUCTION,
        )
    }
}