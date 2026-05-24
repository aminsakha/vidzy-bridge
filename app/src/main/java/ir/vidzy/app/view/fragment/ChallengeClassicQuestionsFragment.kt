package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.*
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.FragmentChallengeClassicQuestionsBinding
import ir.vidzy.app.model.ChallengeQuestionUiModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.ChallengeQuestionsAdapter

class ChallengeClassicQuestionsFragment : BaseFragment() {

    override fun fragmentTag() = "ChallengeClassicQuestionsFragment"

    private lateinit var binding: FragmentChallengeClassicQuestionsBinding
    private var challengeQuestionsList: MutableLiveData<List<ChallengeQuestionUiModel>>? = null
    private var invalidTextQuestionId: MutableLiveData<Long?>? = null

    private var onAddAnswer: ((MutableList<Pair<String, Long>>) -> Unit)? = null
    private var onSubmitAnswerClick: (() -> Unit)? = null
    private var onValidateAnswers: ((MutableList<Pair<String, Long>>) -> Boolean)? = null
    private var userSelectedAnswers: MutableList<Pair<String, Long>> = mutableListOf()
    private var answerAdapter: ChallengeQuestionsAdapter? = null

    fun setValue(
        challengeQuestionsList: MutableLiveData<List<ChallengeQuestionUiModel>>,
        invalidTextQuestionId: MutableLiveData<Long?>,
        onAddAnswer: (MutableList<Pair<String, Long>>) -> Unit,
        onSubmitAnswerClick: () -> Unit,
        onValidateAnswers: (MutableList<Pair<String, Long>>) -> Boolean,
    ): ChallengeClassicQuestionsFragment {
        this.challengeQuestionsList = challengeQuestionsList
        this.invalidTextQuestionId = invalidTextQuestionId

        this.onAddAnswer = onAddAnswer
        this.onSubmitAnswerClick = onSubmitAnswerClick
        this.onValidateAnswers = onValidateAnswers
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentChallengeClassicQuestionsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initObserver()
    }

    private fun initObserver() {
        challengeQuestionsList?.observe(viewLifecycleOwner) { questions ->
            initQuestionList(questions)
        }

        invalidTextQuestionId?.observe(viewLifecycleOwner) { invalidQuestionId ->
            invalidQuestionId?.let { answerAdapter?.showTextValidationError(it) }
        }
    }

    private fun initView() =
        with(binding) {
            btnSubmitAnswer.apply {
                disableButton()
                setVidzyClickListener {
                    val isValid = onValidateAnswers?.invoke(userSelectedAnswers) ?: true
                    if (!isValid) return@setVidzyClickListener
                    onAddAnswer?.invoke(userSelectedAnswers)
                    onSubmitAnswerClick?.invoke()
                }
            }
        }

    private fun initQuestionList(questions: List<ChallengeQuestionUiModel>) =
        with(binding.rvAnswerQuestion) {
            val answerAdapter =
                ChallengeQuestionsAdapter(
                    objects = questions.toMutableList(),
                    onWriteAnswer = { answer, id ->
                        userSelectedAnswers.removeAll { it.second == id }
                        if (answer.isNotEmpty()) userSelectedAnswers.add(Pair(answer, id))
                        enableSubmitAnswerButton()
                    },
                    onItemSelect = { answer, id ->
                        userSelectedAnswers.removeAll { it.second == id }
                        userSelectedAnswers.add(Pair(answer, id))
                        enableSubmitAnswerButton()
                    },
                    onItemsSelect = { answer, id ->
                        userSelectedAnswers.add(Pair(answer, id))
                        enableSubmitAnswerButton()
                    },
                    onRemoveItem = { id ->
                        userSelectedAnswers.removeAll { it.first == id }
                        enableSubmitAnswerButton()
                    },
                )
            this@ChallengeClassicQuestionsFragment.answerAdapter = answerAdapter
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = answerAdapter
        }

    private fun enableSubmitAnswerButton() =
        with(binding.btnSubmitAnswer) {
            val questions = challengeQuestionsList?.value.orEmpty()
            val answeredQuestionIds = userSelectedAnswers.map { it.second }.toSet()
            if (questions.isNotEmpty() && questions.all { it.id in answeredQuestionIds }) {
                enableButton()
            } else {
                disableButton()
            }
        }
}
