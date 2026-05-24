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
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.button.MaterialButton
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentChallengeCardQuestionsBinding
import ir.vidzy.app.model.ChallengeQuestionUiModel
import ir.vidzy.app.model.FormOptionUiModel
import ir.vidzy.app.model.QuestionOptionUiModel
import ir.vidzy.app.util.extension.bindImageUrl
import ir.vidzy.app.util.extension.disableButton
import ir.vidzy.app.util.extension.enableButton
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.ChallengeAnswersAdapter

class ChallengeCardQuestionsFragment : BaseFragment() {

    override fun fragmentTag(): String = "challengeQuestionsFragment"

    private lateinit var binding: FragmentChallengeCardQuestionsBinding
    private var challengeQuestionsList: MutableLiveData<List<ChallengeQuestionUiModel>>? = null
    private var singleChallengeQuestions: MutableLiveData<ChallengeQuestionUiModel>? = null
    private var selectedAnswerIds: MutableLiveData<Set<String>> = MutableLiveData()
    private var isFirstQuestion: MutableLiveData<Boolean>? = null
    private var isLastQuestion: MutableLiveData<Boolean>? = null
    private var questionNum: MutableLiveData<Int> = MutableLiveData(0)
    private var isSubmitAnswerSuccessful: MutableLiveData<Boolean> = MutableLiveData(false)
    private var invalidTextQuestionId: MutableLiveData<Long?>? = null
    private var onNextQuestionClick: ((MutableList<String>) -> Unit)? = null
    private var onPreviousQuestionClick: (() -> Unit)? = null
    private var onRegisterQuestionClick: ((MutableList<String>) -> Unit)? = null
    private var onValidateTextAnswer: ((MutableList<String>) -> Boolean)? = null

    private var currentQuestionAnswer: Set<String> = emptySet()

    private var userAnswer: String? = null
    private var userSelectedAnswers: MutableList<String> = mutableListOf()
    private var answerAdapter: ChallengeAnswersAdapter? = null

    fun setValue(
        challengeQuestionsList: MutableLiveData<List<ChallengeQuestionUiModel>>,
        singleChallengeQuestion: MutableLiveData<ChallengeQuestionUiModel>,
        selectedAnswerIds: MutableLiveData<Set<String>>,
        firstQuestion: MutableLiveData<Boolean>,
        lastQuestion: MutableLiveData<Boolean>,
        questionNum: MutableLiveData<Int>,
        isSubmitAnswerSuccessful: MutableLiveData<Boolean>,
        invalidTextQuestionId: MutableLiveData<Long?>,
        onNextQuestionClick: (MutableList<String>) -> Unit,
        onPreviousQuestionClick: () -> Unit,
        onRegisterQuestionClick: (MutableList<String>) -> Unit,
        onValidateTextAnswer: (MutableList<String>) -> Boolean,
    ): ChallengeCardQuestionsFragment {
        this.challengeQuestionsList = challengeQuestionsList
        this.singleChallengeQuestions = singleChallengeQuestion
        this.selectedAnswerIds = selectedAnswerIds
        this.isFirstQuestion = firstQuestion
        this.isLastQuestion = lastQuestion
        this.questionNum = questionNum
        this.isSubmitAnswerSuccessful = isSubmitAnswerSuccessful
        this.invalidTextQuestionId = invalidTextQuestionId
        this.onNextQuestionClick = onNextQuestionClick
        this.onPreviousQuestionClick = onPreviousQuestionClick
        this.onRegisterQuestionClick = onRegisterQuestionClick
        this.onValidateTextAnswer = onValidateTextAnswer
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentChallengeCardQuestionsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initObserver()
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun initObserver() =
        with(binding) {
            isLastQuestion?.observe(viewLifecycleOwner) { isLast ->
                if (isLast) {
                    btnNextQuestion.text =
                        getString(R.string.challenge_register_question_button_text)
                    RegisterAnswerGroup.show()
                    imgRegisterAnswerWarning.setMargins(
                        bottomMarginPx =
                            resources.getDimensionPixelSize(R.dimen.margin_padding_normal),
                        topMarginPx = resources.getDimensionPixelSize(R.dimen.margin_padding_small),
                    )
                } else {
                    btnNextQuestion.text = getString(R.string.challenge_next_question_button_text)
                    RegisterAnswerGroup.hide()
                    imgRegisterAnswerWarning.setMargins(bottomMarginPx = 0, topMarginPx = 0)
                }
            }

            isFirstQuestion?.observe(viewLifecycleOwner) { isFirst ->
                btnBeforeQuestion.updateState(isFirst)
            }

            selectedAnswerIds.observe(viewLifecycleOwner) {
                currentQuestionAnswer = it
                val question = singleChallengeQuestions?.value ?: return@observe
                handleQuestionAnswers(question.type, question.options, question.id)
            }

            singleChallengeQuestions?.observe(viewLifecycleOwner) { data ->
                data?.let { question ->
                    txtQuestionTitle.text = question.title
                    question.imageUrl?.let { imageHash ->
                        imgQuestion.apply {
                            bindImageUrl(imageUrl = imageHash, cornerRadius = 0f)
                            imgQuestionContainer.show()
                        }
                    } ?: imgQuestionContainer.gone()
                    handleQuestionAnswers(question.type, question.options, question.id)
                }
                btnNextQuestion.disableButton()
            }

            invalidTextQuestionId?.observe(viewLifecycleOwner) { invalidQuestionId ->
                val currentQuestionId = singleChallengeQuestions?.value?.id ?: return@observe
                if (invalidQuestionId == currentQuestionId) {
                    answerAdapter?.showTextValidationError()
                }
            }

            val progressState =
                MediatorLiveData<Pair<Int, Boolean>>().apply {
                    addSource(questionNum) { number ->
                        value = number to (isSubmitAnswerSuccessful.value ?: false)
                    }
                    addSource(isSubmitAnswerSuccessful) { success ->
                        value = (questionNum.value ?: 0) to success
                    }
                }

            progressState.observe(viewLifecycleOwner) { (number, success) ->
                initProgressbar(number, success)
            }
        }

    private fun initView() =
        with(binding) {
            btnNextQuestion.setVidzyClickListener {
                val lastAnswerData =
                    if (userAnswer != null) mutableListOf(userAnswer!!) else userSelectedAnswers

                val isTextQuestion =
                    singleChallengeQuestions?.value?.type == QuestionOptionUiModel.TextBox ||
                        singleChallengeQuestions?.value?.type == QuestionOptionUiModel.TextArea
                if (isTextQuestion) {
                    val isValid = onValidateTextAnswer?.invoke(lastAnswerData) ?: true
                    if (!isValid) {
                        hideKeyboard()
                        return@setVidzyClickListener
                    }
                }

                when {
                    isLastQuestion?.value == true -> onRegisterQuestionClick?.invoke(lastAnswerData)
                    userAnswer != null -> onNextQuestionClick?.invoke(mutableListOf(userAnswer!!))
                    userSelectedAnswers.isNotEmpty() ->
                        onNextQuestionClick?.invoke(userSelectedAnswers)
                }
                hideKeyboard()
            }

            btnBeforeQuestion.setVidzyClickListener { onPreviousQuestionClick?.invoke() }
        }

    private fun initProgressbar(number: Int, isSubmitAnswerSuccessful: Boolean) =
        with(binding) {
            val totalSize = challengeQuestionsList?.value?.size ?: return@with
            val answeredCount = number.coerceAtLeast(0)
            val progress =
                if (isSubmitAnswerSuccessful) 1f else answeredCount.toFloat() / totalSize.toFloat()
            answerProgressbar.setSmoothProgress(progress, 500)
            txtEndPercent.text =
                if (isSubmitAnswerSuccessful) "100%" else "${(progress * 100).toInt()}%"
        }

    private fun handleQuestionAnswers(
        type: QuestionOptionUiModel,
        options: List<FormOptionUiModel>?,
        questionId: Long,
    ) =
        with(binding) {
            val emptyData =
                listOf(
                    FormOptionUiModel(
                        0L,
                        questionId,
                        "",
                        singleChallengeQuestions!!.value!!.type,
                        null,
                    )
                )

            userAnswer = null
            userSelectedAnswers.clear()

            when (type) {
                QuestionOptionUiModel.TextBox ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        onItemSelect = { answer -> userAnswer = answer },
                        onRemoveItem = {},
                    )

                QuestionOptionUiModel.TextArea ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        onItemSelect = { answer -> userAnswer = answer },
                        onRemoveItem = {},
                    )

                QuestionOptionUiModel.Radio ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        onItemSelect = { answer -> userAnswer = answer },
                        onRemoveItem = {},
                    )

                QuestionOptionUiModel.ChackBox ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        onItemSelect = { answer -> userSelectedAnswers.add(answer) },
                        onRemoveItem = { id ->
                            userSelectedAnswers.removeAll { it == id }
                            if (userSelectedAnswers.isEmpty()) btnNextQuestion.disableButton()
                        },
                    )

                QuestionOptionUiModel.ImageChoice ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        spanCount = 2,
                        onItemSelect = { answer -> userSelectedAnswers.add(answer) },
                        onRemoveItem = { id ->
                            userSelectedAnswers.removeAll { it == id }
                            if (userSelectedAnswers.isEmpty()) btnNextQuestion.disableButton()
                        },
                    )

                QuestionOptionUiModel.None -> rvAnswerQuestion.adapter = null
            }
        }

    private fun initOptionList(
        options: List<FormOptionUiModel>,
        spanCount: Int = 1,
        onItemSelect: (answer: String) -> Unit,
        onRemoveItem: (optionId: String) -> Unit,
    ) =
        with(binding.rvAnswerQuestion) {
            val adapter =
                ChallengeAnswersAdapter(
                    items = options.toMutableList(),
                    questionValidator = singleChallengeQuestions?.value?.validator,
                    selectedAnswerIds = currentQuestionAnswer,
                    onItemSelected = {
                        binding.btnNextQuestion.enableButton()
                        onItemSelect(it)
                    },
                    onRemoveItem = onRemoveItem,
                )
            answerAdapter = adapter
            adapter.setPreSelectedAnswers()
            layoutManager = GridLayoutManager(context, spanCount)
            setHasFixedSize(true)
            this.adapter = adapter
        }

    private fun MaterialButton.updateState(isFirst: Boolean) {
        isEnabled = !isFirst
        if (isFirst) {
            setBackgroundColor(ContextCompat.getColor(context, R.color.gray200))
            setTextColor(ContextCompat.getColor(context, R.color.gray_disable))
        } else {
            setBackgroundColor(ContextCompat.getColor(context, R.color.primary_color_purple_500))
            setTextColor(ContextCompat.getColor(context, R.color.white))
        }
    }

    private fun hideKeyboard() {
        val window = requireActivity().window
        val controller = WindowInsetsControllerCompat(window, window.decorView)

        requireView().clearFocus()
        controller.hide(WindowInsetsCompat.Type.ime())
    }
}
