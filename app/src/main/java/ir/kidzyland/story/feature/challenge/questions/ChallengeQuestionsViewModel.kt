package ir.kidzyland.story.feature.challenge.questions

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.domain.usecases.challenge.GetChallengeQuestionsUseCase
import ir.kidzyland.domain.usecases.challenge.SubmitAnswerUseCase
import ir.kidzyland.domain.usecases.challenge.ValidateChallengeAnswerUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.model.toPresentation
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ChallengeQuestionsViewModel.Factory::class)
class ChallengeQuestionsViewModel
@AssistedInject
constructor(
    @Assisted private val challengeId: Long,
    @Assisted challengeTitle: String,
    private val savedStateHandle: SavedStateHandle,
    private val getQuestions: GetChallengeQuestionsUseCase,
    private val validateAnswer: ValidateChallengeAnswerUseCase,
    private val submitAnswer: SubmitAnswerUseCase,
    private val sendEvent: ISendEventUseCase,
) :
    MviViewModel<
        ChallengeQuestionsContract.State,
        ChallengeQuestionsContract.Action,
        ChallengeQuestionsContract.Effect,
    >(ChallengeQuestionsContract.State(title = challengeTitle)) {
    init {
        loadQuestions()
    }

    override fun onAction(action: ChallengeQuestionsContract.Action) {
        when (action) {
            is ChallengeQuestionsContract.Action.OptionClicked ->
                selectOption(action.questionId, action.optionId)

            is ChallengeQuestionsContract.Action.TextChanged ->
                changeText(action.questionId, action.value)

            is ChallengeQuestionsContract.Action.NextClicked -> nextQuestion(action.questionId)
            is ChallengeQuestionsContract.Action.PreviousClicked ->
                previousQuestion(action.questionId)

            ChallengeQuestionsContract.Action.RetryClicked -> loadQuestions()
            ChallengeQuestionsContract.Action.BackClicked -> requestBack()
            ChallengeQuestionsContract.Action.ExitConfirmed -> exit()
            ChallengeQuestionsContract.Action.ExitDismissed ->
                updateUiState { copy(showExitConfirmation = false) }
        }
    }

    private fun loadQuestions() {
        if (uiState.value.isQuestionsLoading) return
        updateUiState {
            copy(isQuestionsLoading = true, errorMessage = null, unavailableMessage = null)
        }
        viewModelScope.launch {
            val questionsResult = getQuestions(challengeId)
            val error = (questionsResult as? Result.Error)?.error
            if (error != null) {
                if (error == Error.WrongFormat) {
                    updateUiState {
                        copy(
                            isQuestionsLoading = false,
                            unavailableMessage =
                                UiText.StringResource(R.string.challenge_questions_unavailable),
                        )
                    }
                    return@launch
                }
                updateUiState { copy(isQuestionsLoading = false, errorMessage = error.toUiText()) }
                sendEvent(
                    AppAnalyticsEvents.ChallengeError(error.message ?: error.javaClass.simpleName)
                )
                return@launch
            }
            val questions = (questionsResult as Result.Success).data.map { it.toPresentation() }
            if (questions.any { it.type !in QuestionType.entries }) {
                updateUiState {
                    copy(
                        isQuestionsLoading = false,
                        unavailableMessage =
                            UiText.StringResource(R.string.challenge_questions_unavailable),
                    )
                }
                return@launch
            }
            restoreAnswers(questions)
        }
    }

    private fun restoreAnswers(questions: List<ChallengeQuestionUiModel>) {
        val restored =
            savedStateHandle.get<Bundle>("answers")?.takeIf {
                it.getLong("challengeId") == challengeId
            }
        val answers =
            questions
                .mapNotNull { question ->
                    val answer = restored?.getBundle(question.id.toString())
                    if (answer?.getString("type") != question.type.name) return@mapNotNull null
                    val draft =
                        when (question.type) {
                            QuestionType.TEXT_BOX,
                            QuestionType.TEXT_AREA ->
                                answer.getString("value")?.let {
                                    AnswerDraft.Text(it.take(question.maxLength))
                                }

                            QuestionType.RADIO,
                            QuestionType.CHECK_BOX,
                            QuestionType.IMAGE_CHOICE -> {
                                val ids = answer.getLongArray("options")?.toSet().orEmpty()
                                val validIds = question.options.map { it.id }.filter { it in ids }
                                AnswerDraft.Choice(
                                    (if (question.type == QuestionType.RADIO) validIds.take(1)
                                        else validIds)
                                        .toSet()
                                )
                            }

                            else -> null
                        }
                    draft?.let { question.id to it }
                }
                .toMap()
        val index =
            questions.indexOfFirst { it.id == restored?.getLong("questionId") }.coerceAtLeast(0)
        updateUiState {
            copy(
                questions = questions,
                answers = answers,
                currentQuestionIndex = index,
                isQuestionsLoading = false,
                validationError =
                    questions.getOrNull(index)?.let { question ->
                        answers[question.id]?.let { validationError(question, it) }
                    },
            )
        }
        saveAnswers()
        if (restored == null) sendQuestionEvent()
    }

    private fun changeText(questionId: Long, value: String) {
        if (uiState.value.isQuestionsLoading) return
        val question = uiState.value.currentQuestion?.takeIf { it.id == questionId } ?: return
        val text = value.take(question.maxLength)
        updateUiState {
            copy(
                answers = answers + (questionId to AnswerDraft.Text(text)),
                validationError = validationError(question, AnswerDraft.Text(text)),
            )
        }
        saveAnswers()
    }

    private fun selectOption(questionId: Long, optionId: Long) {
        val state = uiState.value
        val question = state.currentQuestion?.takeIf { it.id == questionId } ?: return
        if (state.isQuestionsLoading || question.options.none { it.id == optionId }) return
        if (
            question.type !in
                listOf(QuestionType.RADIO, QuestionType.CHECK_BOX, QuestionType.IMAGE_CHOICE)
        )
            return
        val selectedIds = (state.answers[questionId] as? AnswerDraft.Choice)?.optionIds.orEmpty()
        val updatedIds =
            when {
                question.type == QuestionType.RADIO -> setOf(optionId)
                optionId in selectedIds -> selectedIds - optionId
                else -> selectedIds + optionId
            }
        val draft = AnswerDraft.Choice(updatedIds)
        updateUiState {
            copy(
                answers = answers + (questionId to draft),
                validationError = validationError(question, draft),
            )
        }
        saveAnswers()
    }

    private fun nextQuestion(questionId: Long) {
        val state = uiState.value
        if (state.isQuestionsLoading) return
        val question = state.currentQuestion?.takeIf { it.id == questionId } ?: return
        val error = validationError(question, state.answers[question.id])
        updateUiState { copy(validationError = error) }
        if (error != null || state.currentQuestionIndex >= state.questions.lastIndex) return
        selectQuestion(state.currentQuestionIndex + 1)
        sendQuestionEvent()
    }

    private fun previousQuestion(questionId: Long) {
        val state = uiState.value
        if (
            state.isQuestionsLoading ||
                state.currentQuestion?.id != questionId ||
                state.currentQuestionIndex <= 0
        )
            return
        selectQuestion(state.currentQuestionIndex - 1)
    }

    private fun selectQuestion(index: Int) {
        updateUiState {
            val question = questions[index]
            val answer = answers[question.id]
            copy(
                currentQuestionIndex = index,
                validationError = answer?.let { validationError(question, it) },
            )
        }
        saveAnswers()
    }

    private fun validationError(question: ChallengeQuestionUiModel, answer: AnswerDraft?): UiText? =
        when (
            validateAnswer(
                type = question.type,
                value = (answer as? AnswerDraft.Text)?.value.orEmpty(),
                validator = question.validator,
                selectedOptionIds = (answer as? AnswerDraft.Choice)?.optionIds.orEmpty(),
                options = question.options,
            )
        ) {
            null -> null
            Error.Empty -> UiText.StringResource(R.string.challenge_questions_required)
            Error.NotEnough ->
                UiText.StringResource(
                    R.string.challenge_questions_min_length,
                    question.validator?.minLength ?: 0,
                )

            else -> UiText.StringResource(R.string.challenge_questions_invalid)
        }

    private fun saveAnswers() {
        val state = uiState.value
        savedStateHandle["answers"] =
            Bundle().apply {
                putLong("challengeId", challengeId)
                state.currentQuestion?.id?.let { putLong("questionId", it) }
                state.answers.forEach { (id, draft) ->
                    val question = state.questions.firstOrNull { it.id == id } ?: return@forEach
                    putBundle(
                        id.toString(),
                        Bundle().apply {
                            putString("type", question.type.name)
                            when (draft) {
                                is AnswerDraft.Text -> putString("value", draft.value)
                                is AnswerDraft.Choice ->
                                    putLongArray("options", draft.optionIds.toLongArray())
                            }
                        },
                    )
                }
            }
    }

    private fun requestBack() {
        if (uiState.value.answers.isEmpty()) exit()
        else updateUiState { copy(showExitConfirmation = true) }
    }

    private fun exit() {
        viewModelScope.coroutineContext.cancelChildren()
        savedStateHandle.remove<Bundle>("answers")
        updateUiState { copy(answers = emptyMap(), showExitConfirmation = false) }
        emitSideEffect(ChallengeQuestionsContract.Effect.NavigateBack)
    }

    private fun sendQuestionEvent() {
        val state = uiState.value
        if (state.currentQuestion == null) return
        val type =
            when (state.currentQuestion?.type) {
                QuestionType.RADIO,
                QuestionType.CHECK_BOX,
                QuestionType.IMAGE_CHOICE -> "multiple_choice"

                else -> "text"
            }
        sendEvent(
            AppAnalyticsEvents.ChallengeStart(state.title, type, state.currentQuestionIndex + 1)
        )
    }

    @AssistedFactory
    interface Factory {
        fun create(challengeId: Long, challengeTitle: String): ChallengeQuestionsViewModel
    }
}
