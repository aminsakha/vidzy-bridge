package ir.vidzy.app.view.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentSettingUsageTimerBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.viewmodel.SettingViewModel
import java.math.RoundingMode
import java.text.DecimalFormat


class SettingUsageTimerFragment : BaseFragment() {


    override fun fragmentTag(): String = "SettingUsageTimerFragment"

    private lateinit var viewModel: SettingViewModel
    private lateinit var binding: FragmentSettingUsageTimerBinding

    var prevProgress: Int = 0

    private lateinit var context: Context


    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d("fragmentState", "onAttach : UsageTimerFragment , context is : ${getContext()}")
        this.context = getContext()!!
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("fragmentState", "onCreate : UsageTimerFragment")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("fragmentState", "onDestroy : UsageTimerFragment")

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SettingViewModel::class.java)
        binding = FragmentSettingUsageTimerBinding.inflate(inflater, container, false)
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    private fun initViews() {


        prevProgress = binding.timerProgressBar.progress

        binding.usageTimerSwitch.setVidzyClickListener {
            val setting = viewModel.newUserSetting.value
            if (binding.usageTimerSwitch.isChecked) {
                setting?.inAppPresenceLimitationHourPerDay = 8
            } else {
                setting?.inAppPresenceLimitationHourPerDay = 0
            }
            viewModel.newUserSetting.value = setting
        }

        binding.usageTimerSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                binding.usageTimerSwitch.setBackgroundResource(R.drawable.bg_switch_button_putple)
                binding.wholeUsageTimerTextView.show()
                binding.remainUsageTimerTextView.show()
                binding.remainUsageTimerHolderTextView.show()
                binding.wholeUsageTimerTextView.text =
                    context.getString(R.string.setting_usage_timer_whole_time, prevProgress.toString())

            } else {
                binding.usageTimerSwitch.setBackgroundResource(R.drawable.bg_setting_switch_button)
                binding.wholeUsageTimerTextView.gone()
                binding.remainUsageTimerTextView.gone()
                binding.remainUsageTimerHolderTextView.gone()
            }
        }

        binding.timerProgressBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val dif = progress - prevProgress
                if (dif > 0) {
                    binding.decreaseTimeButton.setBackgroundResource(R.drawable.ic_decrease_timer_dark)
                    binding.increaseTimeButton.setBackgroundResource(R.drawable.ic_increase_timer_green)
                } else {
                    binding.decreaseTimeButton.setBackgroundResource(R.drawable.ic_decrease_timer_red)
                    binding.increaseTimeButton.setBackgroundResource(R.drawable.ic_increase_timer_dark)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                seekBar?.let {
                    prevProgress = it.progress
                    binding.wholeUsageTimerTextView.text =
                        context.getString(R.string.setting_usage_timer_whole_time, prevProgress.toString())

                    if (binding.usageTimerSwitch.isChecked) {
                        val setting = viewModel.newUserSetting.value
                        setting?.inAppPresenceLimitationHourPerDay = it.progress
                        viewModel.newUserSetting.value = setting
                    }
                }
            }

        })
    }

    private fun initObservers() {

        viewModel.newUserSetting.observe(requireActivity()) {
            handleTimerSwitchButton(it.inAppPresenceLimitationHourPerDay)
        }

    }

    private fun handleTimerSwitchButton(inAppPresenceLimitationHourPerDay: Int?) {
        val switchIsOff =
            inAppPresenceLimitationHourPerDay == null || inAppPresenceLimitationHourPerDay == 0
        var remainTime =
            (viewModel.getWholeUsageTime().toFloat() - viewModel.getUsedUsageTime().toFloat()).div(
                3600
            )
        val df = DecimalFormat("#.#")
        df.roundingMode = RoundingMode.CEILING
        remainTime = df.format(remainTime).toFloat()
        if (remainTime < 0)
            remainTime = 0F

        context?.let {
            binding.remainUsageTimerTextView.text =
                context.getString(R.string.setting_usage_timer_remain_time, remainTime.toString())

        }
        if (switchIsOff) {
            binding.usageTimerSwitch.let {
                if (it.isChecked) {
                    it.toggle()
                }
            }
            binding.wholeUsageTimerTextView.gone()
            binding.remainUsageTimerTextView.gone()
            binding.remainUsageTimerHolderTextView.gone()
            binding.timerProgressBar.progress = 0
        } else {
            binding.usageTimerSwitch.let {
                if (!it.isChecked) {
                    it.toggle()
                }
            }
            binding.wholeUsageTimerTextView.show()
            binding.remainUsageTimerTextView.show()
            binding.remainUsageTimerHolderTextView.show()
            binding.timerProgressBar.progress = inAppPresenceLimitationHourPerDay!!
            binding.wholeUsageTimerTextView.text =
                context.getString(
                    R.string.setting_usage_timer_whole_time,
                    inAppPresenceLimitationHourPerDay!!.toString()
                )

        }
    }


}