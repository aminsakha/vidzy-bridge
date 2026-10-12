package ir.vidzy.tv

import android.app.Application
import android.content.Context
import android.content.Intent
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import ir.vidzy.domain.usecase.environment.InitializeRuntimeConfigUseCase
import ir.vidzy.tv.crash.CrashActivity
import javax.inject.Inject
import kotlin.system.exitProcess

@HiltAndroidApp
class App : Application() {

    @Inject
    lateinit var initializeRuntimeConfigUseCase: InitializeRuntimeConfigUseCase

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Installed before FirebaseInitProvider runs, so Crashlytics wraps this handler:
        // Crashlytics records the fatal crash first, then delegates here for our own reporting.
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            try {
                val intent =
                    CrashActivity.createIntent(
                        this,
                        throwable.toString(),
                        throwable.stackTrace.joinToString(separator = "\r\n", postfix = "\r\n"),
                    )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            exitProcess(0)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        initializeRuntimeConfigUseCase()
    }
}
