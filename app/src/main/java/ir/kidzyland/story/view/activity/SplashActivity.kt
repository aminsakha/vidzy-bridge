package ir.kidzyland.story.view.activity

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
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
class SplashActivity : AppCompatActivity() {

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

                splashVideo.addAnimatorListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator?) {
                        super.onAnimationEnd(animation)
                        lifecycleScope.launch {
//                            delay(1000)

                            if (viewModel.isOnBoardingPageHasShown())
                                startMainActivity()
                            else
                                startOnBoardingActivity()
                        }
                    }
                })
            }
        }
    }

    private fun startOnBoardingActivity() {
        startActivity(Intent(this@SplashActivity, OnBoardingActivity::class.java))
        viewModel.setOnBoardingPageHasShown(true)
        finish()
    }

    private fun startMainActivity() {
        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
        finish()
    }
}