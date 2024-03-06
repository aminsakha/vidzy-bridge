package ir.vidzy.app.view.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentSettingReportBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.viewmodel.SettingViewModel


class SettingReportFragment : BaseFragment() {

    override fun fragmentTag(): String {
        return "SettingReportFragment"
    }

    private lateinit var viewModel: SettingViewModel

    private lateinit var binding: FragmentSettingReportBinding


    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d("fragmentState", "onAttach : ReportFragment , context is : ${getContext()}")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("fragmentState", "onCreate : ReportFragment")

    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("fragmentState", "onDestroy : ReportFragment")

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SettingViewModel::class.java)
        binding = FragmentSettingReportBinding.inflate(inflater, container, false)

        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }


    private fun initViews() {

        binding.monthlyTextView.isSelected = true
        binding.weeklyTextView.isSelected = true

        binding.weeklyReportHolder.setOnClickListener {
            binding.weeklyRadioGroup.performClick()
        }

        binding.monthlyReportHolder.setOnClickListener {
            binding.monthlyRadioGroup.performClick()
        }

        binding.reportSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                binding.reportSwitch.setBackgroundResource(R.drawable.bg_switch_button_putple)
            } else
                binding.reportSwitch.setBackgroundResource(R.drawable.bg_setting_switch_button)
        }

        binding.weeklyRadioGroup.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked)
                binding.weeklyReportHolder.setBackgroundResource(R.drawable.bg_text_view_pink)
            else
                binding.weeklyReportHolder.setBackgroundResource(R.drawable.bg_text_view_grey)
        }

        binding.monthlyRadioGroup.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked)
                binding.monthlyReportHolder.setBackgroundResource(R.drawable.bg_text_view_pink)
            else
                binding.monthlyReportHolder.setBackgroundResource(R.drawable.bg_text_view_grey)
        }


        binding.reportSwitch.setVidzyClickListener {
            viewModel.apply {
                val setting = newUserSetting.value
                setting?.enableSendSMS = !setting?.enableSendSMS!!
                newUserSetting.value = setting
            }
        }

        binding.weeklyRadioGroup.setVidzyClickListener {
            val setting = viewModel.newUserSetting.value
            if (binding.weeklyRadioGroup.isChecked) {
                setting?.enableSendSMS = true
                setting?.periodTypeSendingSMS = "weekly"
            } else {
                setting?.enableSendSMS = true
                setting?.periodTypeSendingSMS = "monthly"
            }

            viewModel.newUserSetting.value = setting
        }

        binding.monthlyRadioGroup.setVidzyClickListener {
            val setting = viewModel.newUserSetting.value
            if (binding.weeklyRadioGroup.isChecked) {
                setting?.enableSendSMS = true
                setting?.periodTypeSendingSMS = "monthly"
            } else {
                setting?.enableSendSMS = true
                setting?.periodTypeSendingSMS = "weekly"
            }

            viewModel.newUserSetting.value = setting

        }

        binding.btnConfirm.setVidzyClickListener {
            viewModel.apply {
                saveSettingChanges(newUserSetting.value!!)
                newUserSetting.value?.periodTypeSendingSMS?.let {
                    clickOnSaveReportButton(it)
                }
            }
        }

    }

    private fun handleRadioButtons(periodTypeSendingSMS: String?) {

        when (periodTypeSendingSMS) {
            "monthly" -> {
                if (binding.weeklyRadioGroup.isChecked)
                    binding.weeklyRadioGroup.toggle()

                if (!binding.monthlyRadioGroup.isChecked)
                    binding.monthlyRadioGroup.toggle()
            }

            else -> {
                if (!binding.weeklyRadioGroup.isChecked)
                    binding.weeklyRadioGroup.toggle()

                if (binding.monthlyRadioGroup.isChecked)
                    binding.monthlyRadioGroup.toggle()
            }
        }
    }


    private fun initObservers() {

        viewModel.newUserSetting.observe(viewLifecycleOwner) { newUserSetting ->
            newUserSetting?.let {
                handleReportSwitchButton(it.enableSendSMS!!, it.periodTypeSendingSMS)
            }
        }

    }

    private fun handleReportSwitchButton(reportIsOn: Boolean, periodTypeSendingSMS: String?) {
        binding.reportSwitch.isChecked = reportIsOn
        if (!reportIsOn) {
            if (binding.weeklyRadioGroup.isChecked)
                binding.weeklyRadioGroup.toggle()

            if (binding.monthlyRadioGroup.isChecked)
                binding.monthlyRadioGroup.toggle()
        } else {
            handleRadioButtons(periodTypeSendingSMS)
        }
    }

}