package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.adapter.KeyboardGridViewAdapter
import ir.vidzy.app.viewmodel.SettingViewModel
import kotlinx.android.synthetic.main.fragment_setting_base.answerTextView
import kotlinx.android.synthetic.main.fragment_setting_base.btnConfirm
import kotlinx.android.synthetic.main.fragment_setting_base.keyboard
import kotlinx.android.synthetic.main.fragment_setting_base.multiplyTextView
import kotlinx.android.synthetic.main.fragment_setting_base.setPasswordTextView


@AndroidEntryPoint
class SettingBaseFragment : BaseFragment() {


    override fun fragmentTag(): String = "ProfileBaseFragment"

    var correctAnswer = 0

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
        return inflater.inflate(R.layout.fragment_setting_base, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

    }

    private fun initView() {
        initKeyboard()
        initMultiplicationTable()

        btnConfirm.setVidzyClickListener {
            viewModel.checkMultiplePassword(answerTextView.text, correctAnswer)
        }

        setPasswordTextView.setVidzyClickListener {
            viewModel.setCurrentState(SettingViewModel.SettingDialogState.CREATE_PASSWORD)
        }
    }

    private fun initMultiplicationTable() {
        val firstNumber = getRandomNumber()
        val secondNumber = getRandomNumber()
        correctAnswer = firstNumber * secondNumber
        multiplyTextView.text = "$firstNumber * $secondNumber = ?"

    }

    private fun initKeyboard() {
        val numberList = ArrayList<String>()
        for (number in 1..9) {
            numberList.add("$number")
        }
        numberList.add("")
        numberList.add("0")
        numberList.add("12")
        val adapter = KeyboardGridViewAdapter(numberList, requireContext()) {
            if (it != "12") {
                answerTextView.append(it)
            } else {
                removeOneCharacter()
            }
        }
        keyboard.adapter = adapter
    }

    private fun removeOneCharacter() {
        var text = answerTextView.text.toString()
        if (text.isNotEmpty()) {
            text = text.substring(0, text.length - 1);
            answerTextView.text = text
        }
    }

    private fun getRandomNumber(): Int {
        return (0..9).random()
    }

}