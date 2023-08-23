package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.databinding.FragmentSettingCreatePasswordBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.viewmodel.SettingViewModel


@AndroidEntryPoint
class SettingCreatePasswordFragment : BaseFragment() {

    override fun fragmentTag(): String = "CreatePasswordFragment"

    private lateinit var viewModel: SettingViewModel
    private lateinit var binding: FragmentSettingCreatePasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SettingViewModel::class.java)
        binding = FragmentSettingCreatePasswordBinding.inflate(inflater, container, false)
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()

    }

    private fun initObservers() {

    }

    fun initViews() {

        binding.btnConfirm.setVidzyClickListener {
            viewModel.setPassword(binding.passwordEditText.text.toString() , binding.confirmPasswordEditText.text.toString())

        }

    }

}