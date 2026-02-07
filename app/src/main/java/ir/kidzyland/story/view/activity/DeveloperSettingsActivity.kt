package ir.kidzyland.story.view.activity


import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityDeveloperSettingsBinding
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.viewmodel.DeveloperSettingsViewModel

@AndroidEntryPoint
class DeveloperSettingsActivity : BaseActivity() {

    private lateinit var binding: ActivityDeveloperSettingsBinding

    private val viewModel: DeveloperSettingsViewModel by viewModels()
    override fun activityName(): String {
        return "DeveloperSettingsActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!BuildConfig.DEBUG) {
            finish()
            return
        }
        binding = ActivityDeveloperSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.lifecycleOwner = this
        initViews()
        observeViewModel()
    }

    private fun observeViewModel() =
        binding.apply {
            viewModel.isProduction.observe(this@DeveloperSettingsActivity) {
                rbProduction.isChecked = it
                rbSandbox.isChecked = it.not()
            }

            viewModel.restartEventFromScratch.observe(this@DeveloperSettingsActivity) {
                restartApp()
            }

            viewModel.messageEvent.observe(this@DeveloperSettingsActivity) { messageEvent ->
                messageEvent?.showToast(this@DeveloperSettingsActivity)
            }
            viewModel.userAndDeviceInfo.observe(this@DeveloperSettingsActivity) {
                txtUserInfoDescription.text = it
            }
        }

    private fun initViews() =
        binding.apply {
            vm = viewModel
            lifecycleOwner = this@DeveloperSettingsActivity
            rgEnvironment.setOnCheckedChangeListener { _, checkedId ->
                val currentIsProduction = RuntimeConfig.env.isProduction

                when (checkedId) {
                    R.id.rbProduction -> {
                        if (!currentIsProduction) {
                            showChangeEnvironmentConfirmDialog(isProduction = true)
                        }
                    }

                    R.id.rbSandbox -> {
                        if (currentIsProduction) {
                            showChangeEnvironmentConfirmDialog(isProduction = false)
                        }
                    }
                }
            }
            edtAccessToken.setText(RuntimeConfig.accessToken)


            edtRefreshToken.setText(RuntimeConfig.refreshToken)

        }

    private fun showChangeEnvironmentConfirmDialog(isProduction: Boolean) {
        val envName =
            if (isProduction) {
                getString(R.string.dev_settings_env_production)
            } else {
                getString(R.string.dev_settings_env_sandbox)
            }
        val message = getString(R.string.dev_settings_change_env_message, envName)
        DialogManager.showConfirmationDialogNewDesign(
            context = this,
            message = message,
            positiveButtonTextRes = R.string.button_confirm_text_en,
            negativeButtonTextRes = R.string.button_cancel_text_en,
            onPositive = { viewModel.setEnvironmentVariables(isProduction) },
            onNegative = { resetEnvironmentSelection() },
            closeDialogWhenClickOutside = true,
            nightMode = false,
        )
    }

    private fun resetEnvironmentSelection() {
        binding.apply {
            rbProduction.isChecked = RuntimeConfig.env.isProduction
            rbSandbox.isChecked = RuntimeConfig.env.isProduction.not()
        }
    }

    private fun restartApp() {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        val restartIntent = Intent.makeRestartActivityTask(launchIntent.component)
        restartIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(restartIntent)
        Runtime.getRuntime().exit(0)
    }
}
