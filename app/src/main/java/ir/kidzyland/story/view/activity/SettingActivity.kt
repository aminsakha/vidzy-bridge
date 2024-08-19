package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySettingBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.viewmodel.SettingViewModel


@AndroidEntryPoint
class SettingActivity : BaseActivity() {

    override fun activityName(): String = "SettingActivity"

    private lateinit var binding: ActivitySettingBinding

    companion object {
        fun showSetting(context: Context) {
            context.startActivity(Intent(context, SettingActivity::class.java))
        }
    }

    private val viewModel: SettingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }

    private fun initViews() {
        binding.apply {

//            btnBack.setStoryClickListener {
//                onBackPressed()
//            }

        }
    }


    private fun initObservers() {
        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.errorEvent.observe(this) { error ->
            error.showToast(this)
        }

        viewModel.loading.observe(this) { loading ->
            if (loading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }



        viewModel.profileEmptyStateCause.observe(this) { state ->

                when (state) {
                    EmptyStateCause.Internet -> showInternetError {
//                        viewModel.getAvatarsFromServer()
                    }

                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError {
//                        viewModel.getAvatarsFromServer()
                    }
                }
                hideNoData()
            viewModel.stopLoading()
        }

        viewModel.profileNoDataViewStateCause.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showInternetError {
                    viewModel.profileNoDataViewStateCause.value = EmptyStateCause.None
                    viewModel.getProfile()
                }

                EmptyStateCause.Server -> showServerError {
                    viewModel.profileNoDataViewStateCause.value = EmptyStateCause.None
                    viewModel.getProfile()
                }

                else -> hideNoData()
            }
        }

        viewModel.closeProfileActivity.observe(this) { dismiss ->
            if (dismiss) {
                super.onBackPressed()
            }
        }
    }


    override fun onResume() {
        super.onResume()


        viewModel.getProfile()

        viewModel.sendScreenViewEvent(activityName())
    }

    /**
     * Error in ui
     */
    private fun showInternetError(action: () -> Unit) {
        binding.settingNoData.setData(
            R.drawable.bg_error,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry
        ) {
//            binding.settingNoData.gone()
            action()
        }
//        binding.settingNoData.show()
    }

    private fun showServerError(action: () -> Unit) {
        binding.settingNoData.setData(
            R.drawable.bg_error,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
//            binding.settingNoData.gone()
            action()
        }
//        binding.settingNoData.show()
    }

    private fun hideNoData() {
//        binding.settingNoData.gone()
    }
}