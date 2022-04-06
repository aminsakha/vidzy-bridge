package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.htmlToString
import ir.vidzy.app.util.extension.start
import ir.vidzy.app.util.extension.stop
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.fragment_login_about.*

class LoginAboutFragment : BaseFragment() {

    private lateinit var viewModel: LoginViewModel

    override fun fragmentTag(): String = "AboutFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        return inflater.inflate(R.layout.fragment_login_about, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

        initObserver()
    }

    private fun initView() {
        if (!viewModel.isAboutTextEmpty()) {
            description.text = viewModel.getAboutText()?.htmlToString()
            textLoading.stop()
        } else {
            textLoading.start()
        }

    }

    private fun initObserver() {
        viewModel.aboutUsText.observe(viewLifecycleOwner) { text ->
            textLoading.stop()
            description.text = text.htmlToString()
        }
    }


}