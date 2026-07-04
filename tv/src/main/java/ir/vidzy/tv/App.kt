package ir.vidzy.tv

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import ir.vidzy.domain.usecase.environment.InitializeRuntimeConfigUseCase
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    @Inject
    lateinit var initializeRuntimeConfigUseCase: InitializeRuntimeConfigUseCase

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        initializeRuntimeConfigUseCase()
    }
}
