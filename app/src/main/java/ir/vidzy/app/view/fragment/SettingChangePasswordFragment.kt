package ir.vidzy.app.view.fragment

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView.OnEditorActionListener
import androidx.lifecycle.ViewModelProvider
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentSettingChangePasswordBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.activity.SettingActivity.Companion.LEAST_SETTING_CHARACTER_LENGTH
import ir.vidzy.app.viewmodel.SettingViewModel


class SettingChangePasswordFragment : BaseFragment() {


    override fun fragmentTag(): String {
        return "SettingSetPasswordFragment"
    }

    lateinit var binding: FragmentSettingChangePasswordBinding
    private lateinit var viewModel: SettingViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SettingViewModel::class.java)
        binding = FragmentSettingChangePasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initObservers()
    }

    private fun initView() {

        binding.passwordEditText.setOnEditorActionListener(OnEditorActionListener { v, keyCode, event ->
            if (event != null && event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                // hide virtual keyboard
                val imm =
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.passwordEditText.getWindowToken(), 0)
                return@OnEditorActionListener true
            }
            false
        })

        binding.previousPasswordEditText.setOnEditorActionListener(OnEditorActionListener { v, keyCode, event ->
            if (event != null && event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                // hide virtual keyboard
                val imm =
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.previousPasswordEditText.getWindowToken(), 0)
                return@OnEditorActionListener true
            }
            false
        })

        binding.confirmPasswordEditText.setOnEditorActionListener(OnEditorActionListener { v, keyCode, event ->
            if (event != null && event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                // hide virtual keyboard
                val imm =
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.confirmPasswordEditText.getWindowToken(), 0)
                return@OnEditorActionListener true
            }
            false
        })

        if (viewModel.isSetPassword()) {
            binding.previousPasswordEditText.show()
        } else {
            binding.previousPasswordEditText.gone()
        }

        binding.previousPasswordEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.enteredPreviousPassword = s.toString()
            }

            override fun afterTextChanged(s: Editable?) {

            }

        })

        binding.passwordEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.newPassword = s.toString()
                if (!s.isNullOrEmpty()) {
                    if (s.length < LEAST_SETTING_CHARACTER_LENGTH) {
                        binding.passwordEditText.setBackgroundResource(R.drawable.bg_edit_text_red)
                    } else {
                        binding.passwordEditText.setBackgroundResource(R.drawable.bg_edit_text_green)
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }

        })

        binding.confirmPasswordEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.confirmNewPassword = s.toString()
                if (!s.isNullOrEmpty()) {
                    if (s.length < LEAST_SETTING_CHARACTER_LENGTH) {
                        binding.confirmPasswordEditText.setBackgroundResource(R.drawable.bg_edit_text_red)
                    } else {
                        if (s.toString() == binding.passwordEditText.text.toString()) {
                            binding.confirmPasswordEditText.setBackgroundResource(R.drawable.bg_edit_text_green)
                        } else {
                            binding.confirmPasswordEditText.setBackgroundResource(R.drawable.bg_edit_text_red)
                        }
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }

        })

        binding.btnConfirm.setVidzyClickListener {
            viewModel.clickOnSavePasswordButton()
            viewModel.checkAndSaveSettingChanges(requireContext())
        }
    }

    private fun initObservers() {

        viewModel.passwordIsWrong.observe(viewLifecycleOwner) {
            if (it)
                showWrongPasswordView()
        }

    }

    private fun showWrongPasswordView() {
        try {
            YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.previousPasswordEditText)
            binding.previousPasswordEditText.setBackgroundResource(R.drawable.bg_edit_texts_wrong)
        } catch (e: Exception) {
            Logger.e(e)
        }
    }

}