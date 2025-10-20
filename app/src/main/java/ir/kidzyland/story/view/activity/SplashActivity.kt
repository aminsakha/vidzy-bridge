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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    override fun onStart() {
        super.onStart()

        viewModel.resetUpdateCheckFlag()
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

            lifecycleScope.launch {
                MusicManager.getInstance().playSplashSound(this@SplashActivity)
                delay(300)
                YoYo.with(Techniques.FadeInUp).duration(500).playOn(txtVersions)

                // we removed animation end callback cause some devices had problem to run call back method
                // and used an adapted delay for waiting animation playing
                delay(2300)
                if (viewModel.isOnBoardingPageHasShown())
                    startHomeActivityFromSplash()
                else
                    startOnBoardingActivity()
            }
        }
    }

    private fun startOnBoardingActivity() {
        startActivity(Intent(this@SplashActivity, OnBoardingActivity::class.java))
        viewModel.setOnBoardingPageHasShown(true)
        finish()
    }

    private fun startHomeActivityFromSplash() {
        val intent = Intent(this@SplashActivity, HomeActivity::class.java)
        intent.putExtra(HomeActivity.IS_FROM_SPLASH_SCREEN, true)
        startActivity(intent)
        finish()
    }
}