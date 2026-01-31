package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.DecelerateInterpolator
import androidx.activity.viewModels
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySettingBinding
import ir.kidzyland.story.model.NightModeUiModel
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

    private fun initViews() = with(binding) {

        setNightModeSwitchSelected(viewModel.getNightModeState())

        btnBack.setStoryClickListener {
            onBackPressed()
        }

        btnDayMode.setOnClick {
            viewModel.changeNighMode(NightModeUiModel.DAY)
            sendUserChangedNightModeEvent(NightModeUiModel.DAY.name)
            setNightModeSwitchSelected(NightModeUiModel.DAY.name)
        }

        btnAutoMode.setOnClick {
            viewModel.changeNighMode(NightModeUiModel.AUTO)
            sendUserChangedNightModeEvent(NightModeUiModel.AUTO.name)
            setNightModeSwitchSelected(NightModeUiModel.AUTO.name)
        }

        btnNighMode.setOnClick {
            viewModel.changeNighMode(NightModeUiModel.NIGHT)
            sendUserChangedNightModeEvent(NightModeUiModel.AUTO.name)
            setNightModeSwitchSelected(NightModeUiModel.NIGHT.name)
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

        viewModel.isNightMode.observe(this) { isNightMode ->

            val fadeIn = AlphaAnimation(0.5f, 1f).apply {
                duration = 1000
                interpolator = DecelerateInterpolator()
            }

            binding.bgSetting.setImageResource(
                if (isNightMode)
                    R.drawable.bg_profile_night
                else
                    R.drawable.bg_profile_day
            )

            binding.bgSetting.startAnimation(fadeIn)

        }

    }

    private fun setNightModeSwitchSelected(nightMode: String) = with(binding) {
        val nightSelected: Boolean
        val daySelected: Boolean
        val autoSelected: Boolean
        val nightIcon: Int
        val dayIcon: Int
        val autoIcon: Int
        val animateView: View

        when (nightMode) {
            NightModeUiModel.NIGHT.name -> {
                nightSelected = true
                daySelected = false
                autoSelected = false

                nightIcon = R.drawable.ic_moon_selected
                dayIcon = R.drawable.ic_sun_unselected
                autoIcon = R.drawable.ic_auto_night_mode_unselected

                animateView = icNight
            }

            NightModeUiModel.DAY.name -> {
                nightSelected = false
                daySelected = true
                autoSelected = false

                nightIcon = R.drawable.ic_moon_unselected
                dayIcon = R.drawable.ic_sun_selected
                autoIcon = R.drawable.ic_auto_night_mode_unselected

                animateView = icDay
            }

            else -> {
                nightSelected = false
                daySelected = false
                autoSelected = true

                nightIcon = R.drawable.ic_moon_unselected
                dayIcon = R.drawable.ic_sun_unselected
                autoIcon = R.drawable.ic_auto_night_mode_selected

                animateView = icAuto
            }
        }

        btnNighMode.selected(nightSelected)
        btnDayMode.selected(daySelected)
        btnAutoMode.selected(autoSelected)

        icNight.setImageResource(nightIcon)
        icDay.setImageResource(dayIcon)
        icAuto.setImageResource(autoIcon)

        animateSlideInUp(animateView)
    }

    private fun animateSlideInUp(view: View, duration: Long = 500, delay: Long = 0) {
        try {
            YoYo.with(Techniques.SlideInUp)
                .duration(duration)
                .delay(delay)
                .playOn(view)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun sendUserChangedNightModeEvent(mode: String) {
        viewModel.sendUserChangedNightModeEvent(mode)
    }

    override fun onResume() {
        super.onResume()
        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
    }
}