package ir.vidzy.app.view.activity

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.viewmodel.SplashViewModel
import kotlinx.android.synthetic.main.activity_splash.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {

    private val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        initViews()
    }

    override fun onStart() {
        super.onStart()

        viewModel.resetUpdateCheckFlag()
    }

    override fun onStop() {
        super.onStop()
    }

    private fun initViews() {
        txtVersions.text = getString(R.string.splash_version, BuildConfig.VERSION_NAME)

        lifecycleScope.launch {
            MusicManager.getInstance().playSplashSound(this@SplashActivity)

            delay(300)
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(txtVersions)

            splashVideo.addAnimatorListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator?) {
                    super.onAnimationEnd(animation)
                    lifecycleScope.launch {
                        delay(3000)
                        MusicManager.getInstance().stopSplashSound()
                        startMainActivity()
                    }
                }
            })
        }
    }

    private fun startMainActivity() {
        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
        finish()
    }

}