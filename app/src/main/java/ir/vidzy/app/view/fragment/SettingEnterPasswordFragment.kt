package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentSettingEnterPasswordBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.viewmodel.SettingViewModel


@AndroidEntryPoint
class SettingEnterPasswordFragment : BaseFragment() {

    override fun fragmentTag(): String = "SettingEnterPasswordFragment"

    private lateinit var viewModel: SettingViewModel
    private lateinit var binding: FragmentSettingEnterPasswordBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SettingViewModel::class.java)
        binding = FragmentSettingEnterPasswordBinding.inflate(inflater, container, false)
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    private fun initObservers() {

        viewModel.passwordIsWrong.observe(viewLifecycleOwner) {
            showHideWrongPasswordView(it)
        }

        viewModel.errorEvent.observe(viewLifecycleOwner) {
            it.showToast(requireContext())
        }

        viewModel.currentState.observe(viewLifecycleOwner) {
            if (it == SettingViewModel.SettingDialogState.FORGET_PASSWORD) {
                binding.passwordSubTittle.text =
                    getString(R.string.setting_dialog_enter_sms_password)
                binding.passwordImageView.gone()
                binding.setPasswordTextView.gone()
            }

        }
    }

    fun initViews() {

        binding.btnClose?.setVidzyClickListener {
            activity?.onBackPressed()
        }

        binding.setPasswordTextView.setVidzyClickListener {
            viewModel.clickOnForgetPassword()
            viewModel.forgetSettingPassword()
        }

        binding.btnConfirm.setVidzyClickListener {
            viewModel.checkSettingPassword(binding.passwordCodeView.text.toString())
        }
    }

    private fun showHideWrongPasswordView(show: Boolean) {
        if (show) {
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.passwordCodeView)
                binding.passwordCodeView.setBackgroundResource(R.drawable.bg_edit_texts_wrong)
            } catch (e: Exception) {
                Logger.e(e)
            }
        }
    }

}