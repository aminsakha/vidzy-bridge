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
import kotlin.math.roundToInt


class SettingUsageTimerFragment : BaseFragment() {


    override fun fragmentTag(): String = "SettingUsageTimerFragment"

    private lateinit var viewModel: SettingViewModel
    private lateinit var binding: FragmentSettingUsageTimerBinding

    var prevProgress: Int = 0

    private lateinit var context: Context


    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d("fragmentState", "onAttach : UsageTimerFragment , context is : ${getContext()}")
        this.context = requireContext()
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

        prevProgress = viewModel.getWholeUsageTime().div(3600).toInt()


        binding.increaseTimeButton.setVidzyClickListener {
            val progress = binding.timerProgressBar.progress
            if (progress < 8)
                binding.timerProgressBar.progress = progress + 1
        }

        binding.decreaseTimeButton.setVidzyClickListener {
            val progress = binding.timerProgressBar.progress
            if (progress > 0)
                binding.timerProgressBar.progress = progress - 1
        }


        binding.timerProgressBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val dif = progress - prevProgress
                if (dif > 0) {
                    binding.decreaseTimeButton.setBackgroundResource(R.drawable.ic_decrease_timer_dark)
                    binding.increaseTimeButton.setBackgroundResource(R.drawable.ic_increase_timer_green)
                } else if ((dif < 0)) {
                    binding.decreaseTimeButton.setBackgroundResource(R.drawable.ic_decrease_timer_red)
                    binding.increaseTimeButton.setBackgroundResource(R.drawable.ic_increase_timer_dark)
                }

                seekBar?.let {
                    prevProgress = it.progress
                    binding.wholeUsageTimerTextView.text =
                        context.getString(
                            R.string.setting_usage_timer_whole_time,
                            prevProgress.toString()
                        )
                    val setting = viewModel.newUserSetting.value
                    setting?.inAppPresenceLimitationHourPerDay = it.progress
                    viewModel.newUserSetting.value = setting
                }


            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })

        binding.btnConfirm.setVidzyClickListener {
            viewModel.apply {
                newUserSetting.value?.let {
                    saveSettingChanges(it)
                    it.inAppPresenceLimitationHourPerDay?.let { inAppPresenceLimitationHourPerDay ->
                        clickOnSaveTimerButton(inAppPresenceLimitationHourPerDay.toString())
                    }
                }
            }
        }
    }

    private fun initObservers() {

        viewModel.newUserSetting.observe(viewLifecycleOwner) {
            handleTimerUIs(it?.inAppPresenceLimitationHourPerDay)
        }

    }

    private fun handleTimerUIs(inAppPresenceLimitationHourPerDay: Int?) {
        val timerIsOff =
            inAppPresenceLimitationHourPerDay == null || inAppPresenceLimitationHourPerDay == 0
        var remainTime =
            binding.timerProgressBar.progress - viewModel.getUsedUsageTime().toFloat().div(
                3600
            )

        val remainText = toHoursAndMinutes(remainTime)

        if (::context.isInitialized) {
            binding.remainUsageTimerTextView.text = remainText

        }
        if (timerIsOff) {
            binding.wholeUsageTimerTextView.gone()
            binding.remainUsageTimerTextView.gone()
            binding.remainUsageTimerHolderTextView.gone()
            binding.timerProgressBar.progress = 0
        } else {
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

    fun toHoursAndMinutes(number: Float): String {
        val hours = number.toInt()
        val minutes = ((number - hours) * 60).roundToInt()

        return when {
            number < 0 -> "0  دقیقه"
            hours == 0 && minutes == 0 -> "0  دقیقه"
            hours == 0 -> "${minutes} دقیقه "
            else -> "${hours} ساعت و  ${minutes} دقیقه "
        }
    }


}