package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.*
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentChallengeQuestionsBinding
import ir.kidzyland.story.model.challenge.*
import ir.kidzyland.story.view.adapter.ChallengeAnswersAdapter
import ir.kidzyland.story.view.utils.extension.*

class ChallengeQuestionsFragment : BaseFragment() {

    override fun fragmentTag(): String = "ChallengeQuestionsFragment"

    private lateinit var binding: FragmentChallengeQuestionsBinding
    private var challengeQuestionsList: MutableLiveData<List<ChallengeQuestionUiModel>>? = null
    private var singleChallengeQuestions: MutableLiveData<ChallengeQuestionUiModel>? = null
    private var selectedAnswerIds: MutableLiveData<Set<String>> = MutableLiveData()
    private var isFirstQuestion: MutableLiveData<Boolean>? = null
    private var isLastQuestion: MutableLiveData<Boolean>? = null
    private var isSubmitAnswerSuccessful: MutableLiveData<Boolean> = MutableLiveData(false)
    private var questionNum: MutableLiveData<Int> = MutableLiveData(0)
    private var onNextQuestionClick: ((MutableList<String>) -> Unit)? = null
    private var onPreviousQuestionClick: (() -> Unit)? = null
    private var onRegisterQuestionClick: ((MutableList<String>) -> Unit)? = null

    private var currentQuestionAnswer: Set<String> = emptySet()

    private var userAnswer: String? = null
    private var userSelectedAnswers: MutableList<String> = mutableListOf()

    fun setValue(
        challengeQuestionsList: MutableLiveData<List<ChallengeQuestionUiModel>>,
        singleChallengeQuestion: MutableLiveData<ChallengeQuestionUiModel>,
        selectedAnswerIds: MutableLiveData<Set<String>>,
        firstQuestion: MutableLiveData<Boolean>,
        lastQuestion: MutableLiveData<Boolean>,
        questionNum: MutableLiveData<Int>,
        isSubmitAnswerSuccessful: MutableLiveData<Boolean>,
        onNextQuestionClick: (MutableList<String>) -> Unit,
        onPreviousQuestionClick: () -> Unit,
        onRegisterQuestionClick: (MutableList<String>) -> Unit,
    ): ChallengeQuestionsFragment {
        this.challengeQuestionsList = challengeQuestionsList
        this.singleChallengeQuestions = singleChallengeQuestion
        this.selectedAnswerIds = selectedAnswerIds
        this.isFirstQuestion = firstQuestion
        this.isLastQuestion = lastQuestion
        this.isSubmitAnswerSuccessful = isSubmitAnswerSuccessful
        this.questionNum = questionNum
        this.onNextQuestionClick = onNextQuestionClick
        this.onPreviousQuestionClick = onPreviousQuestionClick
        this.onRegisterQuestionClick = onRegisterQuestionClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentChallengeQuestionsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initObserver()
    }

    private fun initObserver() =
        with(binding) {
            isLastQuestion?.observe(viewLifecycleOwner) { isLast ->
                if (isLast) {
                    btnNextQuestion.text =
                        getString(R.string.challenge_register_question_button_text)
                    RegisterAnswerGroup.show()
                } else {
                    btnNextQuestion.text = getString(R.string.challenge_next_question_button_text)
                    RegisterAnswerGroup.gone()
                }
            }

            isFirstQuestion?.observe(viewLifecycleOwner) { isFirst ->
                btnBeforeQuestion.updateState(isFirst)
            }

            singleChallengeQuestions?.observe(viewLifecycleOwner) { data ->
                data?.let { question ->
                    val isMultiOptionTextBox =
                        question.type == QuestionOptionUiModel.TextBox &&
                                question.options != null &&
                                question.options.size > 1
                    if (isMultiOptionTextBox) txtQuestionTitle.gone()
                    txtQuestionTitle.text = question.title
                    question.imageUrl?.let { imageUrl ->
                        imgQuestion.apply {
                            loadRoundedImageWithRetry(
                                imageUrl = imageUrl,
                                cornerInPixel =
                                    resources.getDimensionPixelSize(R.dimen.corner_radius_normal),
                                placeholder = R.drawable.ic_image_placeholder_small,
                            )
                            show()
                        }
                    } ?: imgQuestion.gone()
                    selectedAnswerIds.observe(viewLifecycleOwner) {
                        currentQuestionAnswer = it
                        handleQuestionAnswers(
                            type = question.type,
                            options = question.options,
                            validator = question.validator,
                            imageUrl = question.imageUrl,
                            questionId = question.id,
                        )
                    }
                }
                btnNextQuestion.disableButton()
            }

            val progressState =
                MediatorLiveData<Pair<Int, Boolean>>().apply {
                    addSource(questionNum) { q ->
                        value = q to (isSubmitAnswerSuccessful.value ?: false)
                    }
                    addSource(isSubmitAnswerSuccessful) { success ->
                        value = (questionNum.value ?: 0) to success
                    }
                }

            progressState.observe(viewLifecycleOwner) { (number, isSuccess) ->
                initProgressbar(number, isSuccess)
            }
        }

    private fun initView() =
        with(binding) {
            btnNextQuestion.setStoryClickListener {
                val lastAnswerData =
                    if (userAnswer != null) mutableListOf(userAnswer!!) else userSelectedAnswers
                when {
                    isLastQuestion?.value == true -> onRegisterQuestionClick?.invoke(lastAnswerData)
                    userAnswer != null -> onNextQuestionClick?.invoke(mutableListOf(userAnswer!!))
                    userSelectedAnswers.isNotEmpty() ->
                        onNextQuestionClick?.invoke(userSelectedAnswers)
                }
                hideKeyboard()
            }

            btnBeforeQuestion.setStoryClickListener { onPreviousQuestionClick?.invoke() }
        }

    private fun handleQuestionAnswers(
        type: QuestionOptionUiModel,
        options: List<FormOptionUiModel>?,
        validator: ChallengeQuestionValidator?,
        imageUrl: String?,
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
                        0,
                        null,
                    )
                )

            val isImageUrlNull = imageUrl.isNullOrEmpty()

            // Clear previous answers before setting up the new question
            userAnswer = null
            userSelectedAnswers.clear()

            when (type) {
                QuestionOptionUiModel.TextBox ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        validator = validator,
                        imageUrl = imageUrl,
                        onItemSelect = { answer ->
                            userAnswer = answer
                            toggleVisibilityOnUserInput(this@with)
                        },
                        onRemoveItem = {},
                    )

                QuestionOptionUiModel.TextArea ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        validator = validator,
                        imageUrl = imageUrl,
                        onItemSelect = { answer ->
                            userAnswer = answer
                            toggleVisibilityOnUserInput(this@with)
                        },
                        onRemoveItem = {},
                    )

                QuestionOptionUiModel.Radio ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        imageUrl = imageUrl,
                        spanCount = if (isImageUrlNull) 2 else 1,
                        onItemSelect = { answer ->
                            userAnswer = answer
                            toggleVisibilityOnUserInput(this@with)
                        },
                        onRemoveItem = {},
                    )

                QuestionOptionUiModel.ChackBox ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        imageUrl = imageUrl,
                        spanCount = if (isImageUrlNull) 2 else 1,
                        onItemSelect = { answer ->
                            userSelectedAnswers.add(answer)
                            toggleVisibilityOnUserInputForList(this)
                        },
                        onRemoveItem = { id ->
                            userSelectedAnswers.removeAll { it == id }
                            if (userSelectedAnswers.isEmpty()) btnNextQuestion.disableButton()
                        },
                    )

                QuestionOptionUiModel.ImageChoice ->
                    initOptionList(
                        options = options?.toMutableList() ?: emptyData,
                        imageUrl = imageUrl,
                        spanCount = if (isImageUrlNull) 4 else 2,
                        onItemSelect = { answer ->
                            userSelectedAnswers.add(answer)

                            toggleVisibilityOnUserInputForList(this)
                        },
                        onRemoveItem = { id ->
                            userSelectedAnswers.removeAll { it == id }
                            if (userSelectedAnswers.isEmpty()) btnNextQuestion.disableButton()
                        },
                    )

                QuestionOptionUiModel.File -> {
                    rvAnswerQuestionHorizontal.adapter = null
                    rvAnswerQuestionVertical.adapter = null
                }

                QuestionOptionUiModel.None -> {
                    rvAnswerQuestionHorizontal.adapter = null
                    rvAnswerQuestionVertical.adapter = null
                }
            }
        }

    private fun initOptionList(
        options: List<FormOptionUiModel>,
        validator: ChallengeQuestionValidator? = null,
        imageUrl: String?,
        spanCount: Int = 1,
        onItemSelect: (answer: String) -> Unit,
        onRemoveItem: (optionId: String) -> Unit,
    ) =
        with(binding) {
            val questionImageIsNull = imageUrl.isNullOrEmpty()

            val adapter =
                ChallengeAnswersAdapter(
                    items = options.toMutableList(),
                    selectedAnswerIds = currentQuestionAnswer,
                    questionImageIsNull = questionImageIsNull,
                    onItemSelected = {
                        onItemSelect(it)
                    },
                    validator = validator,
//                    onTextValidationChanged = { isValid ->
//                        if (isValid) binding.btnNextQuestion.enableButton()
//                        else binding.btnNextQuestion.disableButton()
//                    },
                    onRemoveItem = onRemoveItem,
                )

            adapter.setPreSelectedAnswers()

            val recyclerView: RecyclerView =
                if (questionImageIsNull) rvAnswerQuestionHorizontal else rvAnswerQuestionVertical

            if (recyclerView == binding.rvAnswerQuestionVertical) {
                rvAnswerQuestionHorizontal.apply {
                    this.adapter = null
                    gone()
                }
                rvAnswerQuestionVertical.show()
            } else {
                rvAnswerQuestionVertical.apply {
                    this.adapter = null
                    gone()
                }
                rvAnswerQuestionHorizontal.show()
            }

            recyclerView.apply {
                layoutManager = GridLayoutManager(context, spanCount)
                setHasFixedSize(true)
                this.adapter = adapter
            }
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

    private fun MaterialButton.updateState(isFirst: Boolean) {
        isEnabled = !isFirst
        if (isFirst) {
            setBackgroundResource(R.drawable.bg_button_disable)
        } else {
            setBackgroundResource(R.drawable.bg_button_primary)
        }
    }

    private fun MaterialButton.disableButton() {
        setBackgroundResource(R.drawable.bg_button_disable)
        isEnabled = false
    }

    private fun MaterialButton.enableButton() {
        setBackgroundResource(R.drawable.bg_button_gradient_primary)
        isEnabled = true
    }

    private fun hideKeyboard() {
        val window = requireActivity().window
        val controller = WindowInsetsControllerCompat(window, window.decorView)

        requireView().clearFocus()
        controller.hide(WindowInsetsCompat.Type.ime())
    }

    private fun toggleVisibilityOnUserInput(
        binding: FragmentChallengeQuestionsBinding
    ) {
        if (!userAnswer.isNullOrEmpty())
            binding.btnNextQuestion.enableButton()
        else
            binding.btnNextQuestion.disableButton()
    }

    private fun toggleVisibilityOnUserInputForList(
        binding: FragmentChallengeQuestionsBinding
    ) {
        if (userSelectedAnswers.isNotEmpty())
            binding.btnNextQuestion.enableButton()
        else
            binding.btnNextQuestion.disableButton()
    }
}
