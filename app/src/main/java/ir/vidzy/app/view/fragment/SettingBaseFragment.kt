package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.databinding.FragmentSettingBaseBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.adapter.KeyboardGridViewAdapter
import ir.vidzy.app.viewmodel.SettingViewModel


@AndroidEntryPoint
class SettingBaseFragment : BaseFragment() {


    override fun fragmentTag(): String = "ProfileBaseFragment"

    var correctAnswer = 0

    private lateinit var viewModel: SettingViewModel
    private lateinit var binding: FragmentSettingBaseBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SettingViewModel::class.java)
        binding = FragmentSettingBaseBinding.inflate(inflater, container, false)
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

    }

    private fun initView() {
        initKeyboard()
        initMultiplicationTable()

        binding.btnClose?.setVidzyClickListener {
            activity?.onBackPressed()
        }

        binding.btnConfirm.setVidzyClickListener {
            viewModel.checkMultiplePassword(binding.answerTextView.text, correctAnswer)
        }
    }

    private fun initMultiplicationTable() {
        val firstNumber = getRandomNumber()
        val secondNumber = getRandomNumber()
        correctAnswer = firstNumber * secondNumber
        binding.multiplyTextView.text = "$firstNumber * $secondNumber = ?"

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
                binding.answerTextView.append(it)
            } else {
                removeOneCharacter()
            }
        }
        binding.keyboard.adapter = adapter
    }

    private fun removeOneCharacter() {
        var text = binding.answerTextView.text.toString()
        if (text.isNotEmpty()) {
            text = text.substring(0, text.length - 1);
            binding.answerTextView.text = text
        }
    }

    private fun getRandomNumber(): Int {
        return (0..9).random()
    }

}