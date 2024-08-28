package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySettingBinding
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.viewmodel.BaseViewModel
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

            btnBack.setStoryClickListener {
                onBackPressed()
            }

            btnDayMode.setOnClick {
                viewModel.setNighMode(BaseViewModel.NightMode.DAY)
            }

            btnAutoMode.setOnClick {
                viewModel.setNighMode(BaseViewModel.NightMode.AUTO)
            }

            btnNighMode.setOnClick {
                viewModel.setNighMode(BaseViewModel.NightMode.NIGHT)
            }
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

        viewModel.nightMode.observe(this) { nightMode ->

            when (nightMode) {
                BaseViewModel.NightMode.NIGHT.name -> {
                    binding.bgSetting.setImageResource(R.drawable.bg_profile_night)
                }
                else -> {
                    binding.bgSetting.setImageResource(R.drawable.bg_profile_day)
                }
            }
        }

        viewModel.nightModeSwitch.observe(this) { nightMode ->
            setNightModeSelected(nightMode)
        }

    }


    private fun setNightModeSelected(nightMode: String) {
        when (nightMode) {
            BaseViewModel.NightMode.NIGHT.name -> {
                binding.btnNighMode.selected(true)
                binding.btnDayMode.selected(false)
                binding.btnAutoMode.selected(false)

                binding.icNight.setImageResource(R.drawable.ic_moon_selected)
                binding.icDay.setImageResource(R.drawable.ic_sun_unselected)
                binding.icAuto.setImageResource(R.drawable.ic_auto_night_mode_unselected)

                YoYo.with(Techniques.SlideInUp).duration(1000).delay(0)
                    .playOn(binding.icNight)
            }

            BaseViewModel.NightMode.DAY.name -> {
                binding.btnNighMode.selected(false)
                binding.btnDayMode.selected(true)
                binding.btnAutoMode.selected(false)

                binding.icNight.setImageResource(R.drawable.ic_moon_unselected)
                binding.icDay.setImageResource(R.drawable.ic_sun_selected)
                binding.icAuto.setImageResource(R.drawable.ic_auto_night_mode_unselected)

                YoYo.with(Techniques.RotateIn).duration(1000).delay(0)
                    .playOn(binding.icDay)
            }

            else -> {
                binding.btnNighMode.selected(false)
                binding.btnDayMode.selected(false)
                binding.btnAutoMode.selected(true)

                binding.icNight.setImageResource(R.drawable.ic_moon_unselected)
                binding.icDay.setImageResource(R.drawable.ic_sun_unselected)
                binding.icAuto.setImageResource(R.drawable.ic_auto_night_mode_selected)

                YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                    .playOn(binding.icAuto)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkNightMode()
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
            binding.settingNoData.gone()
            action()
        }
        binding.settingNoData.show()
    }

    private fun showServerError(action: () -> Unit) {
        binding.settingNoData.setData(
            R.drawable.bg_error,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.settingNoData.gone()
            action()
        }
        binding.settingNoData.show()
    }

    private fun hideNoData() {
        binding.settingNoData.gone()
    }
}