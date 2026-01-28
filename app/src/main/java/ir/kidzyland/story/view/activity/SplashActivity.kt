package ir.kidzyland.story.view.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySplashBinding
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.viewmodel.SplashViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : BaseActivity() {
    override fun activityName(): String = "SplashActivity"

    private lateinit var binding: ActivitySplashBinding
    private val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    override fun onResume() {
        super.onResume()
        initViews()
        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
    }

    override fun onStop() {
        super.onStop()
        MusicManager.getInstance().stopSplashSound()
    }

    private fun initViews() {

        binding.apply {
            txtVersions.text = getString(R.string.splash_version, BuildConfig.VERSION_NAME)
            if (BuildConfig.DEBUG)
                txtVersions.text = txtVersions.text.toString().plus(" ${RuntimeConfig.environmentType} ")

            lifecycleScope.launch {
                if (!viewModel.isBackgroundMusicMuted())
                    MusicManager.getInstance().playSplashSound(this@SplashActivity)
                delay(300)
                YoYo.with(Techniques.FadeInUp).duration(500).playOn(txtVersions)
                delay(2300)
                startHomeActivityFromSplash()
            }
        }
    }

    private fun startHomeActivityFromSplash() {
        val intent = Intent(this@SplashActivity, HomeActivity::class.java)
        intent.putExtra(HomeActivity.IS_FROM_SPLASH_SCREEN, true)
        startActivity(intent)
        finish()
    }
}
