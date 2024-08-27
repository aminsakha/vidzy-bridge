package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityVidzyInformationBinding
import ir.vidzy.app.util.extension.htmlToString
import ir.vidzy.app.util.extension.orientationInitialization
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.viewmodel.VideoGridListViewModel
import ir.vidzy.app.viewmodel.VidzyInformationViewModel

@AndroidEntryPoint
class VidzyInformationActivity : AppCompatActivity() {

    companion object {

        const val ACTIVITY_TYPE_KEY = "activity_type_key"

        const val ABOUT_US_TYPE = "about_us_type"
        const val PRIVACY_TYPE = "privacy_type"


        fun showAboutUsActivity(context: Context) {
            val intent = Intent(context, VidzyInformationActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE_KEY, ABOUT_US_TYPE)
            context.startActivity(intent)
        }

        fun showPrivacyActivity(context: Context) {
            val intent = Intent(context, VidzyInformationActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE_KEY, PRIVACY_TYPE)
            context.startActivity(intent)
        }
    }

    lateinit var binding: ActivityVidzyInformationBinding

    private val viewModel: VidzyInformationViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationInitialization()
        binding = ActivityVidzyInformationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleActivityTypeIntent()
        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()

        removeSystemUi(window)
    }

    private fun handleActivityTypeIntent() {
        val type = intent.extras?.getString(ACTIVITY_TYPE_KEY)
        type?.let {
            when (it) {
                ABOUT_US_TYPE -> {
                    viewModel.changePageType(VidzyInformationViewModel.VidzyInformationPageType.ABOUT_US)
                }

                PRIVACY_TYPE -> {
                    viewModel.changePageType(VidzyInformationViewModel.VidzyInformationPageType.PRIVACY)
                }
            }
        }
    }

    private fun initViews() {

        binding.toolBar.backButton.setVidzyClickListener {
            onBackPressed()
        }
    }

    private fun initObservers() {


        viewModel.pageType.observe(this) {
            when (it) {
                VidzyInformationViewModel.VidzyInformationPageType.PRIVACY -> {
                    binding.toolBar.titleTextView.text = resources.getString(R.string.login_privacy)
                }

                VidzyInformationViewModel.VidzyInformationPageType.ABOUT_US -> {
                    binding.toolBar.titleTextView.text = resources.getString(R.string.login_about_page)
                }
            }
        }

        viewModel.aboutUsText.observe(this) {
            if (it.isNotEmpty()) {
                binding.description.text = it.htmlToString()
            }
        }

        viewModel.privacyText.observe(this) {
            if (it.isNotEmpty()) {
                binding.description.text = it.htmlToString()
            }
        }
    }
}