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
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.viewmodel.SplashViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashActivity : BaseActivity() {

    private val viewModel: SplashViewModel by viewModels()

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        initViews()
        initObservers()
        viewModel.resetUpdateCheckFlag()
        viewModel.checkAppAccessEnabled()
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onStop() {
        super.onStop()
    }

    private fun initViews() {
        binding.txtVersions.text = getString(R.string.splash_version, BuildConfig.VERSION_NAME)
    }

    private fun initObservers() {
        viewModel.appAccessEnabled.observe(this) { enabled ->
            if (enabled) {
                startSplashFlow()
            } else {
                showAppAccessDisabledDialog()
            }
        }
    }

    private fun startSplashFlow() {
        lifecycleScope.launch {
            if (!viewModel.isBackgroundMusicMuted()) {
                MusicManager.getInstance().playSplashSound(this@SplashActivity)
            }

            delay(300)
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(binding.txtVersions)

            delay(5000)
            MusicManager.getInstance().stopSplashSound()
            startMainActivityFromSplash()
        }
    }

    private fun showAppAccessDisabledDialog() {
        MusicManager.getInstance().stopSplashSound()
        DialogManager.showInformationDialog(
            context = this,
            message = getString(R.string.enter_feature_disabled_dialog_text),
            positiveButtonTextRes = R.string.timer_finished_exit_button,
            onPositive = { finish() },
            onDismiss = { finish() },
        )
    }

    private fun startMainActivityFromSplash() {
        val intent = Intent(this@SplashActivity, MainActivity::class.java)
        intent.putExtra(MainActivity.IS_FROM_SPLASH_SCREEN, true)
        startActivity(intent)
        finish()
    }
}
