package ir.kidzyland.story.view.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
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
    private var startupHandled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        initViews()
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
                txtVersions.text =
                    txtVersions.text.toString().plus(" ${viewModel.getEnvironmentType()} ")

            lifecycleScope.launch {
                if (!viewModel.isBackgroundMusicMuted())
                    MusicManager.getInstance().playSplashSound(this@SplashActivity)
                delay(300)
                YoYo.with(Techniques.FadeInUp).duration(500).playOn(txtVersions)
                viewModel.checkAppAccess()
            }
        }
    }

    private fun initObservers() {
        viewModel.appEntryAllowed.observe(this) { allowed ->
            if (startupHandled) return@observe
            startupHandled = true
            if (allowed) {
                lifecycleScope.launch {
                    delay(2300)
                    startHomeActivityFromSplash()
                }
            } else {
                showAppAccessUnavailableDialog()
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
