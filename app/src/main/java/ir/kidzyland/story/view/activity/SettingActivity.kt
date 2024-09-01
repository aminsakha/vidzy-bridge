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
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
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
                viewModel.setNighMode(NightMode.DAY)
            }

            btnAutoMode.setOnClick {
                viewModel.setNighMode(NightMode.AUTO)
            }

            btnNighMode.setOnClick {
                viewModel.setNighMode(NightMode.NIGHT)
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

        nightModeViewModel.nightMode.observe(this) { nightMode ->
            viewModel.nightModeSwitch.value = nightMode
        }

        viewModel.nightModeSwitch.observe(this) { nightMode ->
            setNightModeSwitchSelected(nightMode)

            when (nightMode) {
                NightMode.NIGHT.name -> {
                    binding.bgSetting.setImageResource(R.drawable.bg_profile_night)
                }

                else -> {
                    binding.bgSetting.setImageResource(R.drawable.bg_profile_day)
                }
            }
        }
    }


    private fun setNightModeSwitchSelected(nightMode: String) {
        when (nightMode) {
            NightMode.NIGHT.name -> {
                binding.btnNighMode.selected(true)
                binding.btnDayMode.selected(false)
                binding.btnAutoMode.selected(false)

                binding.icNight.setImageResource(R.drawable.ic_moon_selected)
                binding.icDay.setImageResource(R.drawable.ic_sun_unselected)
                binding.icAuto.setImageResource(R.drawable.ic_auto_night_mode_unselected)

                YoYo.with(Techniques.SlideInUp).duration(500).delay(0)
                    .playOn(binding.icNight)
            }

            NightMode.DAY.name -> {
                binding.btnNighMode.selected(false)
                binding.btnDayMode.selected(true)
                binding.btnAutoMode.selected(false)

                binding.icNight.setImageResource(R.drawable.ic_moon_unselected)
                binding.icDay.setImageResource(R.drawable.ic_sun_selected)
                binding.icAuto.setImageResource(R.drawable.ic_auto_night_mode_unselected)

                YoYo.with(Techniques.SlideInUp).duration(500).delay(0)
                    .playOn(binding.icDay)
            }

            else -> {
                binding.btnNighMode.selected(false)
                binding.btnDayMode.selected(false)
                binding.btnAutoMode.selected(true)

                binding.icNight.setImageResource(R.drawable.ic_moon_unselected)
                binding.icDay.setImageResource(R.drawable.ic_sun_unselected)
                binding.icAuto.setImageResource(R.drawable.ic_auto_night_mode_selected)

                YoYo.with(Techniques.SlideInUp).duration(500).delay(0)
                    .playOn(binding.icAuto)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.sendScreenViewEvent(activityName())
    }
}