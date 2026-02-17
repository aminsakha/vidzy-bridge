package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySplashBinding
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.getUserDeviceType
import ir.vidzy.app.viewmodel.SplashViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashActivity : BaseActivity() {

    private val viewModel: SplashViewModel by viewModels()

    private lateinit var binding: ActivitySplashBinding
    private var mainStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        initViews()
        initObservers()
    }

    private fun initObservers() {
        viewModel.finishActivity.observe(this) { finish ->
            if (finish)
                startMainActivityFromSplash()
        }
    }

    override fun onStart() {
        super.onStart()

        viewModel.resetUpdateCheckFlag()
    }

    override fun onResume() {
        super.onResume()
        viewModel.sendScreenViewEvent(this::class.simpleName)
    }

    override fun onStop() {
        super.onStop()
    }

    private fun initViews() {
        binding.txtVersions.text = getString(R.string.splash_version, BuildConfig.VERSION_NAME)

        viewModel.sendDeviceTypeEvent(getUserDeviceType().name)

        lifecycleScope.launch {
            if (!viewModel.isBackgroundMusicMuted()) {
                MusicManager.getInstance().playSplashSound(this@SplashActivity)
            }

            delay(300)
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(binding.txtVersions)

            viewModel.startFinishTimer()
            delay(5000)
            MusicManager.getInstance().stopSplashSound()
            startMainActivityFromSplash()
        }
    }

    private fun startMainActivityFromSplash() {
        if (mainStarted) return
        mainStarted = true
        viewModel.finishTimerJob?.cancel()
        val intent = Intent(this@SplashActivity, MainActivity::class.java)
        intent.putExtra(MainActivity.IS_FROM_SPLASH_SCREEN, true)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.finishTimerJob?.cancel()
    }

}
