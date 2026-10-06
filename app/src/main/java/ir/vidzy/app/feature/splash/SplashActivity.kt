package ir.vidzy.app.feature.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.view.activity.BaseActivity
import ir.vidzy.app.view.activity.MainActivity

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ProvideVidzyTheme {
                SplashScreenRoot(
                    onPlaySplashSound = {
                        MusicManager.getInstance().playSplashSound(this)
                    },
                    onStopSplashSound = {
                        MusicManager.getInstance().stopSplashSound()
                    },
                    onNavigateToMain = {
                        MusicManager.getInstance().stopSplashSound()
                        startMainActivityFromSplash()
                    },
                    onFinish = { finish() },
                )
            }
        }
    }

    private fun startMainActivityFromSplash() {
        val intent = Intent(this@SplashActivity, MainActivity::class.java)
        intent.putExtra(MainActivity.IS_FROM_SPLASH_SCREEN, true)
        startActivity(intent)
        finish()
    }
}
