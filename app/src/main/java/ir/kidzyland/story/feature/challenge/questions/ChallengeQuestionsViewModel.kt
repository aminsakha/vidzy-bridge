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
import ir.kidzyland.domain.usecases.challenge.GetChallengeDetailUseCase
import ir.kidzyland.domain.usecases.challenge.GetChallengeQuestionsUseCase
import ir.kidzyland.domain.usecases.challenge.SubmitAnswerUseCase
import ir.kidzyland.domain.usecases.challenge.ValidateChallengeAnswerUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.model.toPresentation
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ChallengeQuestionsViewModel.Factory::class)
class ChallengeQuestionsViewModel @AssistedInject constructor(
    @Assisted private val challengeId: Long,
    private val savedStateHandle: SavedStateHandle,
    private val getQuestions: GetChallengeQuestionsUseCase,
    private val getDetail: GetChallengeDetailUseCase,
    private val getUserProfile: GetUserProfileUseCase,
    private val validateAnswer: ValidateChallengeAnswerUseCase,
    private val submitAnswer: SubmitAnswerUseCase,
    private val sendEvent: ISendEventUseCase,
) : MviViewModel<ChallengeQuestionsContract.State, ChallengeQuestionsContract.Action, ChallengeQuestionsContract.Effect>(
    ChallengeQuestionsContract.State(),
) {
    private var loadJob: Job? = null
    private var userId: Long? = null

    init {
        loadQuestions()
    }

    override fun onAction(action: ChallengeQuestionsContract.Action) {
        when (action) {
            is ChallengeQuestionsContract.Action.TextChanged -> changeText(action.questionId, action.value)
            is ChallengeQuestionsContract.Action.NextClicked -> nextQuestion(action.questionId)
            is ChallengeQuestionsContract.Action.PreviousClicked -> previousQuestion(action.questionId)
            ChallengeQuestionsContract.Action.RetryClicked -> loadQuestions()
            ChallengeQuestionsContract.Action.BackClicked -> requestBack()
            ChallengeQuestionsContract.Action.ExitConfirmed -> exit()
            ChallengeQuestionsContract.Action.ExitDismissed -> updateUiState { copy(showExitConfirmation = false) }
        }
    }

    private fun loadQuestions() {
        if (loadJob?.isActive == true) return
        updateUiState { copy(isQuestionsLoading = true, errorMessage = null, unavailableMessage = null) }
        loadJob = viewModelScope.launch {
            val currentUserId = getUserProfile().first()?.ssoId
            if (userId != null && userId != currentUserId) {
                savedStateHandle.remove<Bundle>("answers")
                updateUiState { copy(answers = emptyMap(), currentQuestionIndex = 0) }
            }
            userId = currentUserId
            val detailRequest = async { getDetail(challengeId) }
            val questionsResult = getQuestions(challengeId)
            val detailResult = detailRequest.await()
            val error = (detailResult as? Result.Error)?.error ?: (questionsResult as? Result.Error)?.error
            if (error != null) {
                if (detailResult is Result.Success && error == Error.WrongFormat) {
                    updateUiState {
                        copy(title = detailResult.data.name.orEmpty(), isQuestionsLoading = false,
                            unavailableMessage = UiText.StringResource(R.string.challenge_questions_unavailable))
                    }
                    return@launch
                }
                updateUiState { copy(isQuestionsLoading = false, errorMessage = error.toUiText()) }
                sendEvent(AppAnalyticsEvents.ChallengeError(error.message ?: error.javaClass.simpleName))
                return@launch
            }
            val detail = (detailResult as Result.Success).data
            val questions = (questionsResult as Result.Success).data.map { it.toPresentation() }
            if (detail.expired || (!detail.started && (detail.fromDateTime <= 0 || System.currentTimeMillis() < detail.fromDateTime)) ||
                questions.any { it.type != QuestionType.TEXT_BOX && it.type != QuestionType.TEXT_AREA }
            ) {
                updateUiState {
                    copy(title = detail.name.orEmpty(), isQuestionsLoading = false,
                        unavailableMessage = UiText.StringResource(R.string.challenge_questions_unavailable))
                }
                return@launch
            }
            val restored = savedStateHandle.get<Bundle>("answers")?.takeIf {
                currentUserId != null && it.getLong("userId") == currentUserId && it.getLong("challengeId") == challengeId
            }
            val answers = questions.mapNotNull { question ->
                val answer = restored?.getBundle(question.id.toString())
                answer?.getString("value")?.takeIf { answer.getString("type") == question.type.name }?.let {
                    question.id to AnswerDraft.Text(it.take(question.maxLength))
                }
            }.toMap()
            val index = questions.indexOfFirst { it.id == restored?.getLong("questionId") }.coerceAtLeast(0)
            updateUiState {
                copy(title = detail.name.orEmpty(), questions = questions, answers = answers,
                    currentQuestionIndex = index, isQuestionsLoading = false,
                    validationError = questions.getOrNull(index)?.let { question ->
                        answers[question.id]?.let { validationError(question, it.value) }
                    })
            }
            saveAnswers()
            if (restored == null) sendQuestionEvent()
        }
    }

    private fun changeText(questionId: Long, value: String) {
        if (uiState.value.isQuestionsLoading) return
        val question = uiState.value.currentQuestion?.takeIf { it.id == questionId } ?: return
        val text = value.take(question.maxLength)
        updateUiState {
            copy(answers = answers + (questionId to AnswerDraft.Text(text)), validationError = validationError(question, text))
        }
        saveAnswers()
    }

    private fun nextQuestion(questionId: Long) {
        val state = uiState.value
        if (state.isQuestionsLoading) return
        val question = state.currentQuestion?.takeIf { it.id == questionId } ?: return
        val error = validationError(question, state.currentAnswer)
        updateUiState { copy(validationError = error) }
        if (error != null || state.currentQuestionIndex >= state.questions.lastIndex) return
        selectQuestion(state.currentQuestionIndex + 1)
        sendQuestionEvent()
    }

    private fun previousQuestion(questionId: Long) {
        val state = uiState.value
        if (state.isQuestionsLoading || state.currentQuestion?.id != questionId || state.currentQuestionIndex <= 0) return
        selectQuestion(state.currentQuestionIndex - 1)
    }

    private fun selectQuestion(index: Int) {
        updateUiState {
            val question = questions[index]
            val answer = answers[question.id] as? AnswerDraft.Text
            copy(currentQuestionIndex = index, validationError = answer?.let { validationError(question, it.value) })
        }
        saveAnswers()
    }

    private fun validationError(question: ChallengeQuestionUiModel, value: String): UiText? =
        when (validateAnswer(question.type, value, question.validator)) {
            null -> null
            Error.Empty -> UiText.StringResource(R.string.challenge_questions_required)
            Error.NotEnough -> UiText.StringResource(R.string.challenge_questions_min_length, question.validator?.minLength ?: 0)
            else -> UiText.StringResource(R.string.challenge_questions_invalid)
        }

    private fun saveAnswers() {
        val state = uiState.value
        savedStateHandle["answers"] = Bundle().apply {
            putLong("userId", userId ?: return)
            putLong("challengeId", challengeId)
            state.currentQuestion?.id?.let { putLong("questionId", it) }
            state.answers.forEach { (id, draft) ->
                val question = state.questions.firstOrNull { it.id == id } ?: return@forEach
                when (draft) {
                    is AnswerDraft.Text -> putBundle(id.toString(), Bundle().apply {
                        putString("type", question.type.name)
                        putString("value", draft.value)
                    })
                }
            }
        }
    }

    private fun requestBack() {
        if (uiState.value.answers.isEmpty()) exit()
        else updateUiState { copy(showExitConfirmation = true) }
    }

    private fun exit() {
        loadJob?.cancel()
        savedStateHandle.remove<Bundle>("answers")
        updateUiState { copy(answers = emptyMap(), showExitConfirmation = false) }
        emitSideEffect(ChallengeQuestionsContract.Effect.NavigateBack)
    }

    private fun sendQuestionEvent() {
        val state = uiState.value
        if (state.currentQuestion == null) return
        sendEvent(AppAnalyticsEvents.ChallengeStart(state.title, "text", state.currentQuestionIndex + 1))
    }

    @AssistedFactory
    interface Factory {
        fun create(challengeId: Long): ChallengeQuestionsViewModel
    }
}
