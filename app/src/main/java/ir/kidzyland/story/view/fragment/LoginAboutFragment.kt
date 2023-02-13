package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.kidzyland.story.databinding.FragmentLoginAboutBinding
import ir.kidzyland.story.view.utils.extension.htmlToString
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.viewmodel.LoginViewModel

class LoginAboutFragment : BaseFragment() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var binding: FragmentLoginAboutBinding

    override fun fragmentTag(): String = "AboutFragment"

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
        binding.description.movementMethod = ScrollingMovementMethod()
        if (!viewModel.isAboutTextEmpty()) {
            binding.description.text = viewModel.getAboutText()?.htmlToString()
            binding.textLoading.stop()
        } else {
            binding.textLoading.start()
        }

    }

    private fun initObserver() {
        viewModel.aboutUsText.observe(viewLifecycleOwner) { text ->
            binding.textLoading.stop()
            binding.description.text = text.htmlToString()
        }
    }


}