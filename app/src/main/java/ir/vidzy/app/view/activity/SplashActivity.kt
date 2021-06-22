package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import kotlinx.android.synthetic.main.activity_splash.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        initViews()
    }

    private fun initViews() {
        txtVersions.text =
            getString(R.string.splash_version, BuildConfig.VERSION_NAME)

        lifecycleScope.launch {
            delay(700)
            YoYo.with(Techniques.FadeIn).duration(500).playOn(splashLogo)
            delay(300)
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(txtVersions)
            delay(3000)

            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }

    }
}