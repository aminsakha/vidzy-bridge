package ir.vidzy.app.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.viewmodel.SettingViewModel
import kotlinx.android.synthetic.main.fragment_setting_password_creaated.btnConfirm


class SettingPasswordCreatedFragment : BaseFragment() {


    override fun fragmentTag(): String =
        "SettingPasswordCreatedFragment"

    private lateinit var viewModel: SettingViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SettingViewModel::class.java)
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_setting_password_creaated, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    private fun initObservers() {

    }

    private fun initViews() {
        btnConfirm.setVidzyClickListener {
            viewModel.setCurrentState(SettingViewModel.SettingDialogState.FINISH)
        }
    }

}