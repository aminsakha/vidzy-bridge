package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.FragmentChallengeClassicQuestionsBinding
import ir.vidzy.app.model.ChallengeQuestionModel
import ir.vidzy.app.util.extension.disableButton
import ir.vidzy.app.util.extension.enableButton
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.adapter.ChallengeQuestionsAdapter

class ChallengeClassicQuestionsFragment : BaseFragment() {

    override fun fragmentTag() = "ChallengeClassicQuestionsFragment"

    private lateinit var binding: FragmentChallengeClassicQuestionsBinding
    private var challengeQuestionsList: MutableLiveData<List<ChallengeQuestionModel>>? = null

    private var onAddAnswer: ((MutableList<Pair<String, Long>>) -> Unit)? = null
    private var onSubmitAnswerClick: (() -> Unit)? = null
    private var userSelectedAnswers: MutableList<Pair<String, Long>> = mutableListOf()

    fun setValue(
        challengeQuestionsList: MutableLiveData<List<ChallengeQuestionModel>>,
        onAddAnswer: (MutableList<Pair<String, Long>>) -> Unit,
        onSubmitAnswerClick: () -> Unit
    ): ChallengeClassicQuestionsFragment {
        this.challengeQuestionsList = challengeQuestionsList

        this.onAddAnswer = onAddAnswer
        this.onSubmitAnswerClick = onSubmitAnswerClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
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
    }

    private fun initView() = with(binding) {
        btnSubmitAnswer.apply {
            disableButton()
            setVidzyClickListener {
                onAddAnswer?.invoke(userSelectedAnswers)
                onSubmitAnswerClick?.invoke()
            }
        }
    }

    private fun initQuestionList(questions: List<ChallengeQuestionModel>) =
        with(binding.rvAnswerQuestion) {
            val answerAdapter = ChallengeQuestionsAdapter(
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
                }
            )
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = answerAdapter
        }

    private fun enableSubmitAnswerButton() = with(binding.btnSubmitAnswer) {
        val questions = challengeQuestionsList?.value.orEmpty()

        val answeredQuestionIds = userSelectedAnswers
            .map { it.second }   // questionId
            .toSet()

        if (questions.isNotEmpty() &&
            questions.all { it.id in answeredQuestionIds }
        ) {
            enableButton()
        } else {
            disableButton()
        }
    }
}
