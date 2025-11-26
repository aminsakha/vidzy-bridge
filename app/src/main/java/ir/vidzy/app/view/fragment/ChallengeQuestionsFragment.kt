package ir.vidzy.app.view.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.button.MaterialButton
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentChallengeQuestionsBinding
import ir.vidzy.app.model.ChallengeQuestionModel
import ir.vidzy.app.model.FormOptionModel
import ir.vidzy.app.model.QuestionOptionModel
import ir.vidzy.app.util.extension.bindImageUrl
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.ChallengeAnswersAdapter

class ChallengeQuestionsFragment : BaseFragment() {

    override fun fragmentTag(): String = "challengeQuestionsFragment"

    private lateinit var binding: FragmentChallengeQuestionsBinding
    private var challengeQuestionsList: MutableLiveData<List<ChallengeQuestionModel>>? = null
    private var singleChallengeQuestions: MutableLiveData<ChallengeQuestionModel>? = null
    private var isFirstQuestion: MutableLiveData<Boolean>? = null
    private var isLastQuestion: MutableLiveData<Boolean>? = null
    private var questionNum: MutableLiveData<Int> = MutableLiveData(0)
    private var onNextQuestionClick: ((MutableList<String>) -> Unit)? = null
    private var onPreviousQuestionClick: (() -> Unit)? = null
    private var onRegisterQuestionClick: ((MutableList<String>) -> Unit)? = null

    private var userAnswer: String? = null
    private var userSelectedAnswers: MutableList<String> = mutableListOf()

    fun setValue(
        challengeQuestionsList: MutableLiveData<List<ChallengeQuestionModel>>,
        singleChallengeQuestion: MutableLiveData<ChallengeQuestionModel>,
        firstQuestion: MutableLiveData<Boolean>,
        lastQuestion: MutableLiveData<Boolean>,
        questionNum: MutableLiveData<Int>,
        onNextQuestionClick: (MutableList<String>) -> Unit,
        onPreviousQuestionClick: () -> Unit,
        onRegisterQuestionClick: (MutableList<String>) -> Unit
    ): ChallengeQuestionsFragment {
        this.challengeQuestionsList = challengeQuestionsList
        this.singleChallengeQuestions = singleChallengeQuestion
        this.isFirstQuestion = firstQuestion
        this.isLastQuestion = lastQuestion
        this.questionNum = questionNum
        this.onNextQuestionClick = onNextQuestionClick
        this.onPreviousQuestionClick = onPreviousQuestionClick
        this.onRegisterQuestionClick = onRegisterQuestionClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentChallengeQuestionsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initObserver()
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun initObserver() = with(binding) {

        isLastQuestion?.observe(viewLifecycleOwner) { isLast ->
            if (isLast) {
                btnNextQuestion.text = getString(R.string.challenge_register_question_button_text)
                RegisterAnswerGroup.show()
            } else {
                btnNextQuestion.text = getString(R.string.challenge_next_question_button_text)
                RegisterAnswerGroup.hide()
            }
        }

        isFirstQuestion?.observe(viewLifecycleOwner) { isFirst ->
            btnBeforeQuestion.updateState(isFirst)
        }

        singleChallengeQuestions?.observe(viewLifecycleOwner) { data ->
            data?.let { question ->
                val isMultiOptionTextBox =
                    question.type == QuestionOptionModel.TextBox && question.options != null && question.options.size > 1
                if (isMultiOptionTextBox)
                    txtQuestionTitle.gone()
                txtQuestionTitle.text = question.title
                question.config?.imageUrl?.let { imageHash ->
                    imgQuestion.apply {
                        bindImageUrl(
                            imageUrl = imageHash,
                            cornerRadius = resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
                                .toFloat()
                        )
                        show()
                    }
                } ?: imgQuestion.gone()
                handleQuestionAnswers(question.type, question.options)
            }
            btnNextQuestion.disableButton()
        }

        questionNum.observe(viewLifecycleOwner, ::initProgressbar)
    }

    private fun initView() = with(binding) {

        btnNextQuestion.setVidzyClickListener {
            when {
                isLastQuestion?.value == true -> onRegisterQuestionClick?.invoke(userSelectedAnswers)
                userAnswer != null -> onNextQuestionClick?.invoke(mutableListOf(userAnswer!!))
                userSelectedAnswers.isNotEmpty() -> onNextQuestionClick?.invoke(userSelectedAnswers)
            }
            hideKeyboard()
        }

        btnBeforeQuestion.setVidzyClickListener {
            onPreviousQuestionClick?.invoke()
        }

    }

    private fun initProgressbar(number: Int) = with(binding) {
        val totalSize = challengeQuestionsList?.value?.size ?: 1
        val progressNumber = (number + 1).toFloat() / totalSize.toFloat()
        answerProgressbar.setSmoothProgress(progressNumber, 500)
        txtEndPercent.text = "${(progressNumber * 100).toInt()}%"
    }

    private fun handleQuestionAnswers(type: QuestionOptionModel, options: List<FormOptionModel>?) =
        with(binding) {
            val emptyData = listOf(
                FormOptionModel(
                    0L, "", singleChallengeQuestions!!.value!!.type, 0, null
                )
            )

            // Clear previous answers before setting up the new question
            userAnswer = null
            userSelectedAnswers.clear()

            when (type) {
                QuestionOptionModel.TextBox ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        onItemSelect = { answer -> userAnswer = answer },
                        onRemoveItem = {}
                    )

                QuestionOptionModel.TextArea -> initOptionList(
                    options = options?.toMutableList() ?: emptyData,
                    onItemSelect = { answer -> userAnswer = answer },
                    onRemoveItem = {}
                )

                QuestionOptionModel.Radio ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        onItemSelect = { answer -> userAnswer = answer },
                        onRemoveItem = {}
                    )

                QuestionOptionModel.ChackBox ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        onItemSelect = { answer -> userSelectedAnswers.add(answer) },
                        onRemoveItem = { id ->
                            userSelectedAnswers.removeAll { it == id }
                            if (userSelectedAnswers.isEmpty())
                                btnNextQuestion.disableButton()
                        }
                    )

                QuestionOptionModel.ImageChoice ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        spanCount = 2,
                        onItemSelect = { answer -> userSelectedAnswers.add(answer) },
                        onRemoveItem = { id ->
                            userSelectedAnswers.removeAll { it == id }
                            if (userSelectedAnswers.isEmpty())
                                btnNextQuestion.disableButton()
                        }
                    )

                QuestionOptionModel.None ->
                    rvAnswerQuestion.adapter = null
            }
        }

    private fun initOptionList(
        options: List<FormOptionModel>,
        spanCount: Int = 1,
        onItemSelect: (answer: String) -> Unit,
        onRemoveItem: (optionId: String) -> Unit
    ) = with(binding.rvAnswerQuestion) {
        val adapter = ChallengeAnswersAdapter(
            items = options.toMutableList(),
            onItemSelected = {
                binding.btnNextQuestion.enableButton()
                onItemSelect(it)
            },
            onRemoveItem = onRemoveItem
        )
        layoutManager = GridLayoutManager(context, spanCount)
        setHasFixedSize(true)
        this.adapter = adapter
    }

    private fun MaterialButton.updateState(isFirst: Boolean) {
        isEnabled = !isFirst
        if (isFirst) {
            setBackgroundColor(ContextCompat.getColor(context, R.color.gray200))
            setTextColor(ContextCompat.getColor(context, R.color.gray600))
        } else {
            setBackgroundColor(ContextCompat.getColor(context, R.color.primary_color_purple_500))
            setTextColor(ContextCompat.getColor(context, R.color.white))
        }
    }

    private fun MaterialButton.disableButton() {
        setBackgroundColor(ContextCompat.getColor(context, R.color.gray200))
        setTextColor(ContextCompat.getColor(context, R.color.gray600))
        isEnabled = false
    }

    private fun MaterialButton.enableButton() {
        setBackgroundColor(ContextCompat.getColor(context, R.color.primary_color_purple_500))
        setTextColor(ContextCompat.getColor(context, R.color.white))
        isEnabled = true
    }

    private fun hideKeyboard() {
        val window = requireActivity().window
        val controller = WindowInsetsControllerCompat(window, window.decorView)

        requireView().clearFocus()
        controller.hide(WindowInsetsCompat.Type.ime())
    }
}