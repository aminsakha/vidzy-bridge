package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.viewmodel.SplashViewModel
import kotlinx.android.synthetic.main.activity_splash.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashActivity : BaseActivity() {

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

    private fun initViews() {
        val videoPath = "android.resource://" + packageName + "/" + R.raw.splash_vidzy
        splashVideo.setVideoURI(videoPath.toUri())
        splashVideo.setOnCompletionListener {
            lifecycleScope.launch {
                delay(500)
                startMainActivity()
            }
        }
        // scale video to be center crop
        splashVideo.setOnPreparedListener { mediaPlayer ->
            val videoRatio = mediaPlayer.videoWidth / mediaPlayer.videoHeight.toFloat()
            val screenRatio = splashVideo.width / splashVideo.height.toFloat()
            val scaleX = videoRatio / screenRatio
            if (scaleX >= 1f) {
                splashVideo.scaleY = scaleX
            } else {
                splashVideo.scaleX = 1f / scaleX
            }
        }

        txtVersions.text = getString(R.string.splash_version, BuildConfig.VERSION_NAME)

        lifecycleScope.launch {
            splashVideo.start()
            delay(300)
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(txtVersions)
        }

    }

    private fun startMainActivity() {
        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
        finish()
    }

}