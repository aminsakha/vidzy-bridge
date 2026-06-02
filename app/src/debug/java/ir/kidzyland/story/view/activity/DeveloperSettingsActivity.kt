package ir.kidzyland.story.view.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.domain.models.auth.SavedToken
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityDeveloperSettingsBinding
import ir.kidzyland.story.databinding.DialogDevImportTokensBinding
import ir.kidzyland.story.view.activity.api_log.ApiLogActivity
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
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
        binding.btnBack.setStoryClickListener { onBackPressedDispatcher.onBackPressed() }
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

            viewModel.copyTokenEvent.observe(this@DeveloperSettingsActivity) {
                if (it == true) {
                    val clipboard =
                        getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip =
                        android.content.ClipData.newPlainText(
                            "Refresh Token",
                            viewModel.refreshToken.value,
                        )
                    clipboard.setPrimaryClip(clip)
                    viewModel.copyTokenEvent.value = false
                    android.widget.Toast.makeText(
                            this@DeveloperSettingsActivity,
                            "Token Copied",
                            android.widget.Toast.LENGTH_SHORT,
                        )
                        .show()
                }
            }

            viewModel.pasteTokenEvent.observe(this@DeveloperSettingsActivity) {
                if (it == true) {
                    val clipboard =
                        getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip = clipboard.primaryClip
                    if (clip != null && clip.itemCount > 0) {
                        viewModel.refreshToken.value = clip.getItemAt(0).text.toString()
                    }
                    viewModel.pasteTokenEvent.value = false
                }
            }

            viewModel.exportTokensEvent.observe(this@DeveloperSettingsActivity) { tokensString ->
                val clipboard =
                    getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("Saved Tokens", tokensString)
                clipboard.setPrimaryClip(clip)
                android.widget.Toast.makeText(
                        this@DeveloperSettingsActivity,
                        "Tokens exported to clipboard",
                        android.widget.Toast.LENGTH_SHORT,
                    )
                    .show()
            }

            viewModel.importTokensEvent.observe(this@DeveloperSettingsActivity) {
                if (it == true) {
                    showImportTokensDialog()
                    viewModel.importTokensEvent.value = false
                }
            }

            viewModel.savedTokens.observe(this@DeveloperSettingsActivity) { tokens ->
                updateSavedTokensList(tokens)
            }

            viewModel.refreshToken.observe(this@DeveloperSettingsActivity) {
                if (edtRefreshToken.text.toString() != it) {
                    edtRefreshToken.setText(it)
                }
            }
        }

    private fun updateSavedTokensList(tokens: List<SavedToken>) {
        binding.llSavedTokenList.removeAllViews()
        tokens.forEach { savedToken ->
            val itemView =
                layoutInflater.inflate(
                    R.layout.item_dev_saved_token,
                    binding.llSavedTokenList,
                    false,
                )
            val txtName = itemView.findViewById<android.widget.TextView>(R.id.txtName)
            val txtToken = itemView.findViewById<android.widget.TextView>(R.id.txtToken)
            val btnUse = itemView.findViewById<android.view.View>(R.id.btnUseToken)
            val btnRemove = itemView.findViewById<android.view.View>(R.id.btnRemoveToken)

            txtName.text = savedToken.name ?: "Unknown User"
            txtToken.text = savedToken.token
            btnUse.setOnClickListener { viewModel.refreshToken.value = savedToken.token }
            btnRemove.setOnClickListener { viewModel.onRemoveTokenClick(savedToken.token) }

            binding.llSavedTokenList.addView(itemView)
        }
    }

    private fun initViews() =
        binding.apply {
            vm = viewModel
            lifecycleOwner = this@DeveloperSettingsActivity
            rgEnvironment.setOnCheckedChangeListener { _, checkedId ->
                val currentIsProduction = viewModel.isProduction.value ?: false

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
            edtAccessToken.setText(viewModel.accessToken.value)

            edtRefreshToken.setText(viewModel.refreshToken.value)

            btnApiLogs.setOnClickListener {
                startActivity(Intent(this@DeveloperSettingsActivity, ApiLogActivity::class.java))
            }
        }

    private fun showChangeEnvironmentConfirmDialog(isProduction: Boolean) {
        val envName =
            if (isProduction) {
                getString(R.string.dev_settings_env_production)
            } else {
                getString(R.string.dev_settings_env_sandbox)
            }
        val message = getString(R.string.dev_settings_change_env_message, envName)
        DialogManager.showConfirmationDialog(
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
            val isProduction = viewModel.isProduction.value ?: false
            rbProduction.isChecked = isProduction
            rbSandbox.isChecked = isProduction.not()
        }
    }

    private fun showImportTokensDialog() {
        val dialogBinding = DialogDevImportTokensBinding.inflate(LayoutInflater.from(this))

        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }

        dialogBinding.btnImport.setOnClickListener {
            val tokens = dialogBinding.edtImportTokens.text.toString()
            if (tokens.isNotEmpty()) {
                viewModel.importTokens(tokens)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun restartApp() {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        val restartIntent = Intent.makeRestartActivityTask(launchIntent.component)
        restartIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(restartIntent)
        Runtime.getRuntime().exit(0)
    }
}
