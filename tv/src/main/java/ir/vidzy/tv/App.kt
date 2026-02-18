package ir.vidzy.tv

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import ir.vidzy.data.datasource.local.EnvironmentLocalDataSource
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.domain.usecase.environment.SetEnvironmentUseCase
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    @Inject
    lateinit var environmentLocalDataSource: EnvironmentLocalDataSource

    @Inject
    lateinit var setEnvironmentUseCase: SetEnvironmentUseCase

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        setEnvironmentUseCase(isProduction = true)
        RuntimeConfig.initialize(environmentLocalDataSource)

    }
}