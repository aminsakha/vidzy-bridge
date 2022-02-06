package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.kidzyland.story.databinding.FragmentLoginAboutBinding
import ir.kidzyland.story.view.utils.extension.htmlToString
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.viewmodel.LoginViewModel

class LoginPrivacyFragment : BaseFragment() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var binding: FragmentLoginAboutBinding

    override fun fragmentTag(): String = " PrivacyFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        binding = FragmentLoginAboutBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

        initObserver()
    }

    private fun initView() {
        if (!viewModel.isPrivacyTextEmpty()) {
            binding.description.text = viewModel.getPrivacyText()?.htmlToString()

        } else {
            binding.textLoading.start()
        }
    }

    private fun initObserver() {
        viewModel.privacyText.observe(viewLifecycleOwner) { text ->
            binding.textLoading.stop()
            binding.description.text = text.htmlToString()
        }
    }


}