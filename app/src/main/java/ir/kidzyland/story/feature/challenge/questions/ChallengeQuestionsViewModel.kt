package ir.kidzyland.story.feature.challenge.questions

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
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.domain.usecases.auth.GetSavesMobileNumberUseCase
import ir.kidzyland.domain.usecases.challenge.GetChallengeQuestionsUseCase
import ir.kidzyland.domain.usecases.challenge.SubmitAnswerUseCase
import ir.kidzyland.domain.usecases.challenge.UploadChallengeFileUseCase
import ir.kidzyland.domain.usecases.challenge.ValidateChallengeAnswerUseCase
import ir.kidzyland.domain.usecases.challenge.ValidateChallengeRecordingUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.AudioRecording
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.model.formatFileSizeMegabytes
import ir.kidzyland.story.feature.challenge.questions.model.toDomain
import ir.kidzyland.story.feature.challenge.questions.model.toPresentation
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ChallengeQuestionsViewModel.Factory::class)
class ChallengeQuestionsViewModel
@AssistedInject
constructor(
    @Assisted private val challengeId: Long,
    @Assisted challengeTitle: String,
    savedStateHandle: SavedStateHandle,
    private val getQuestions: GetChallengeQuestionsUseCase,
    private val validateAnswer: ValidateChallengeAnswerUseCase,
    private val submitAnswer: SubmitAnswerUseCase,
    private val uploadFile: UploadChallengeFileUseCase,
    private val audioSession: ChallengeAudioSession,
    private val validateRecording: ValidateChallengeRecordingUseCase,
    private val getMobileNumber: GetSavesMobileNumberUseCase,
    private val sendEvent: ISendEventUseCase,
) :
    MviViewModel<
            ChallengeQuestionsContract.State,
            ChallengeQuestionsContract.Action,
            ChallengeQuestionsContract.Effect,
            >(ChallengeQuestionsContract.State(title = challengeTitle)) {
    private val answersStateStore = ChallengeAnswersStateStore(savedStateHandle)
    private val uploadJobs = mutableMapOf<Long, Job>()

    private var submitRecordingId: Long? = null

    init {
        audioSession.initialize(
            scope = viewModelScope,
            readAudio = { uiState.value.recordings[it] },
            setAudio = ::setAudio,
            onRecorded = { questionId ->
                submitRecordingId = null
                updateUiState {
                    copy(
                        answers = answers - questionId,
                        validationError = null,
                        submissionError = null
                    )
                }
                saveAnswers()
            },
            onError = ::audioError,
        )
        loadQuestions()
    }

    override fun onAction(action: ChallengeQuestionsContract.Action) {
        when (action) {
            is ChallengeQuestionsContract.Action.RecordClicked -> requestRecording(
                action.questionId,
                action.startImmediately
            )

            is ChallengeQuestionsContract.Action.MicrophoneGranted -> microphoneGranted(
                action.questionId,
                action.startImmediately
            )

            ChallengeQuestionsContract.Action.MicrophoneDenied -> audioSession.permissionRequested =
                true

            ChallengeQuestionsContract.Action.MicrophoneBlocked -> updateUiState {
                copy(
                    showMicrophoneDialog = true
                )
            }

            ChallengeQuestionsContract.Action.MicrophoneDialogDismissed -> updateUiState {
                copy(
                    showMicrophoneDialog = false
                )
            }

            ChallengeQuestionsContract.Action.MicrophoneSettingsClicked -> {
                updateUiState { copy(showMicrophoneDialog = false) }
                emitSideEffect(ChallengeQuestionsContract.Effect.OpenMicrophoneSettings)
            }

            is ChallengeQuestionsContract.Action.RecordingControlClicked -> {
                if (uiState.value.recordings[action.questionId]?.phase == AudioRecording.Phase.Recording) audioSession.stopRecording(
                    action.questionId
                )
                else requestRecording(action.questionId, true)
            }

            is ChallengeQuestionsContract.Action.AudioPlaybackClicked -> toggleAudioPlayback(action.questionId)
            is ChallengeQuestionsContract.Action.AudioSendClicked -> sendAudio(action.questionId)
            is ChallengeQuestionsContract.Action.AudioScreenActiveChanged -> audioSession.setScreenActive(
                action.active
            )

            is ChallengeQuestionsContract.Action.OptionClicked ->
                selectOption(action.questionId, action.optionId)

            is ChallengeQuestionsContract.Action.TextChanged ->
                changeText(action.questionId, action.value)

            is ChallengeQuestionsContract.Action.NextClicked -> nextQuestion(action.questionId)
            is ChallengeQuestionsContract.Action.PreviousClicked ->
                previousQuestion(action.questionId)

            is ChallengeQuestionsContract.Action.UploadClicked -> requestFile(action.questionId)
            is ChallengeQuestionsContract.Action.FileSelected -> startUpload(
                action.questionId,
                action.uri
            )

            is ChallengeQuestionsContract.Action.FileRetryClicked -> retryUpload(action.questionId)
            is ChallengeQuestionsContract.Action.FileCancelled -> cancelUpload(action.questionId)
            is ChallengeQuestionsContract.Action.FileRemoved -> removeFile(action.questionId)
            ChallengeQuestionsContract.Action.SubmitClicked -> requestSubmit()
            ChallengeQuestionsContract.Action.SubmitConfirmed -> submitAnswers()
            ChallengeQuestionsContract.Action.SubmitDismissed -> updateUiState {
                copy(
                    showSubmitConfirmation = false
                )
            }

            ChallengeQuestionsContract.Action.RetryClicked -> loadQuestions()
            ChallengeQuestionsContract.Action.BackClicked -> requestBack()
            ChallengeQuestionsContract.Action.ExitConfirmed -> exit()
            ChallengeQuestionsContract.Action.ExitDismissed ->
                updateUiState { copy(showExitConfirmation = false) }
        }
    }

    private fun loadQuestions() {
        if (uiState.value.isQuestionsLoading || uiState.value.isSubmitting) return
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
        val restored = answersStateStore.read(challengeId, questions)
        val answers = questions.mapNotNull { question ->
            val answer = restored?.answers?.get(question.id) ?: return@mapNotNull null
            val draft = when (answer) {
                is AnswerDraft.Text -> answer.copy(value = answer.value.take(question.maxLength))
                is AnswerDraft.Choice -> {
                    val validIds = question.options.map { it.id }.filter { it in answer.optionIds }
                    AnswerDraft.Choice(
                        (if (question.type == QuestionType.RADIO) validIds.take(1) else validIds).toSet()
                    )
                }

                is AnswerDraft.File -> answer
            }
            question.id to draft
        }.toMap()
        val index =
            questions.indexOfFirst { it.id == restored?.questionId }.coerceAtLeast(0)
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
        if (uiState.value.isQuestionsLoading || uiState.value.isSubmitting) return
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
        if (state.isSubmitting || state.isQuestionsLoading || question.options.none { it.id == optionId }) return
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
        if (state.isQuestionsLoading || state.isSubmitting) return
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
            state.isSubmitting || state.isQuestionsLoading ||
            state.currentQuestion?.id != questionId ||
            state.currentQuestionIndex <= 0
        )
            return
        selectQuestion(state.currentQuestionIndex - 1)
    }

    private fun selectQuestion(index: Int) {
        audioSession.interrupt()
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
                fileHash = (answer as? AnswerDraft.File)?.hash,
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

    private fun requestFile(questionId: Long) {
        val state = uiState.value
        val question =
            state.currentQuestion?.takeIf { it.id == questionId && it.type == QuestionType.FILE }
                ?: return
        if (state.isSubmitting || uploadJobs[questionId]?.isActive == true) return
        emitSideEffect(
            ChallengeQuestionsContract.Effect.PickFile(
                questionId,
                question.fileMimeTypes
            )
        )
    }

    private fun retryUpload(questionId: Long) {
        val draft = uiState.value.answers[questionId] as? AnswerDraft.File ?: return
        if (uploadJobs[questionId]?.isActive != true) startUpload(
            questionId,
            draft.uri,
            draft.isRecordedAudio
        )
    }

    private fun startUpload(questionId: Long, uri: String, isRecordedAudio: Boolean = false) {
        val state = uiState.value
        val question =
            state.questions.firstOrNull { it.id == questionId && it.type == QuestionType.FILE }
                ?: return
        if (state.isSubmitting) return
        if (!isRecordedAudio) submitRecordingId = null
        uploadJobs.remove(questionId)?.cancel()
        updateUiState {
            copy(
                answers = answers + (questionId to AnswerDraft.File(
                    uri,
                    isRecordedAudio = isRecordedAudio,
                    status = AnswerDraft.UploadStatus.Loading
                )),
                validationError = if (currentQuestion?.id == questionId) null else validationError,
                submissionError = null,
            )
        }
        saveAnswers()
        uploadJobs[questionId] = viewModelScope.launch {
            try {
                uploadFile(
                    uri,
                    question.maxFileSizeBytes,
                    question.fileMimeTypes
                ).collect { result ->
                    this@launch.ensureActive()
                    updateUiState {
                        val draft =
                            answers[questionId] as? AnswerDraft.File ?: return@updateUiState this
                        if (draft.uri != uri) return@updateUiState this
                        val updated = when (result) {
                            is Result.Success -> draft.copy(
                                name = result.data.name,
                                hash = result.data.hash,
                                progress = result.data.progress.coerceIn(0, 100),
                                status = if (result.data.hash.isNullOrBlank()) AnswerDraft.UploadStatus.Loading else AnswerDraft.UploadStatus.Success,
                            )

                            is Result.Error -> draft.copy(
                                status = AnswerDraft.UploadStatus.Error,
                                error = fileError(result.error, question)
                            )
                        }
                        copy(answers = answers + (questionId to updated))
                    }
                    if (result is Result.Error && fileError(result.error, question) == null) {
                        emitSideEffect(
                            ChallengeQuestionsContract.Effect.ShowMessage(
                                UiText.StringResource(
                                    R.string.challenge_file_network_error
                                ), isError = true
                            )
                        )
                    }
                    if (result is Result.Success && (result.data.progress == 0 || !result.data.hash.isNullOrBlank())) saveAnswers()
                    if (result is Result.Success && !result.data.hash.isNullOrBlank() && submitRecordingId == questionId) {
                        submitRecordingId = null
                        if (uiState.value.currentQuestion?.id == questionId) submitAnswers()
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive()
                updateUiState {
                    val draft =
                        answers[questionId] as? AnswerDraft.File ?: return@updateUiState this
                    copy(
                        answers = answers + (questionId to draft.copy(
                            status = AnswerDraft.UploadStatus.Error,
                            error = null
                        ))
                    )
                }
                emitSideEffect(
                    ChallengeQuestionsContract.Effect.ShowMessage(
                        UiText.StringResource(R.string.challenge_file_network_error),
                        isError = true
                    )
                )
            }
        }
    }

    private fun fileError(error: Error, question: ChallengeQuestionUiModel): UiText? =
        when (error) {
            Error.FileTooLarge -> UiText.StringResource(
                R.string.challenge_file_too_large,
                formatFileSizeMegabytes(question.maxFileSizeBytes)
            )

            Error.WrongFormat -> UiText.StringResource(R.string.challenge_file_wrong_type)
            Error.NoFile -> UiText.StringResource(R.string.challenge_file_unreadable)
            else -> null
        }

    private fun cancelUpload(questionId: Long) {
        if (uiState.value.isSubmitting) return
        uploadJobs.remove(questionId)?.cancel()
        updateUiState {
            val draft = answers[questionId] as? AnswerDraft.File ?: return@updateUiState this
            if (!draft.hash.isNullOrBlank()) return@updateUiState this
            copy(
                answers = answers + (questionId to draft.copy(
                    status = AnswerDraft.UploadStatus.Cancelled,
                    progress = 0,
                    error = null
                ))
            )
        }
        saveAnswers()
    }

    private fun removeFile(questionId: Long) {
        if (uiState.value.isSubmitting) return
        if (submitRecordingId == questionId) submitRecordingId = null
        uploadJobs.remove(questionId)?.cancel()
        updateUiState {
            copy(
                answers = answers - questionId,
                validationError = null,
                submissionError = null
            )
        }
        saveAnswers()
    }

    private fun requestSubmit() {
        val state = uiState.value
        if (!state.canSubmit) return
        if ((state.answers[state.currentQuestion?.id] as? AnswerDraft.File)?.isRecordedAudio == true) {
            submitAnswers()
        } else if (state.questions.size == 1 && state.currentQuestion?.type == QuestionType.FILE) {
            updateUiState { copy(showSubmitConfirmation = true) }
        } else submitAnswers()
    }

    private fun submitAnswers() {
        val state = uiState.value
        if (state.isSubmitting || state.isQuestionsLoading || state.questions.isEmpty() || state.currentQuestionIndex != state.questions.lastIndex) return
        state.questions.forEachIndexed { index, question ->
            val error = validationError(question, state.answers[question.id])
            if (error != null) {
                selectQuestion(index)
                updateUiState { copy(validationError = error) }
                return
            }
        }
        val answers = state.questions.flatMap { state.answers.getValue(it.id).toDomain(it.id) }
        updateUiState {
            copy(
                isSubmitting = true,
                submissionError = null,
                showSubmitConfirmation = false
            )
        }
        viewModelScope.launch {
            try {
                when (val result = submitAnswer(
                    ChallengeAnswer(
                        challengeId,
                        answers,
                        getMobileNumber().orEmpty()
                    )
                )) {
                    is Result.Success -> {
                        answersStateStore.clear()
                        sendEvent(AppAnalyticsEvents.ChallengeAnswerSubmit(state.title))
                        emitSideEffect(
                            ChallengeQuestionsContract.Effect.ShowMessage(
                                UiText.StringResource(
                                    if ((state.answers[state.currentQuestion?.id] as? AnswerDraft.File)?.isRecordedAudio == true)
                                        R.string.challenge_audio_submitted
                                    else if (state.questions.size == 1 && state.currentQuestion?.type == QuestionType.FILE)
                                        R.string.challenge_file_submitted else R.string.challenge_questions_submitted,
                                )
                            )
                        )
                        emitSideEffect(ChallengeQuestionsContract.Effect.NavigateBack)
                    }

                    is Result.Error -> {
                        updateUiState {
                            copy(
                                isSubmitting = false,
                                submissionError = result.error.toUiText()
                            )
                        }
                        if (state.questions.size == 1 && state.currentQuestion?.type == QuestionType.FILE) {
                            emitSideEffect(
                                ChallengeQuestionsContract.Effect.ShowMessage(
                                    result.error.toUiText(),
                                    isError = true
                                )
                            )
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                updateUiState {
                    copy(
                        isSubmitting = false,
                        submissionError = Error.Unknown.toUiText()
                    )
                }
                if (state.questions.size == 1 && state.currentQuestion?.type == QuestionType.FILE) {
                    emitSideEffect(
                        ChallengeQuestionsContract.Effect.ShowMessage(
                            UiText.StringResource(
                                R.string.challenge_file_network_error
                            ), isError = true
                        )
                    )
                }
            }
        }
    }

    private fun saveAnswers() = answersStateStore.save(challengeId, uiState.value)

    private fun requestBack() {
        val state = uiState.value
        val id = state.currentQuestion?.id
        if (id != null && state.recordings[id]?.let { it.phase == AudioRecording.Phase.Ready && it.uri == null && !it.isBusy } == true) {
            updateUiState { copy(recordings = recordings - id) }
            return
        }
        audioSession.interrupt()
        if (uiState.value.answers.isEmpty() && uiState.value.recordings.values.none { it.uri != null || it.phase == AudioRecording.Phase.Recording || it.isBusy }) exit()
        else updateUiState { copy(showExitConfirmation = true) }
    }

    private fun exit() {
        viewModelScope.coroutineContext.cancelChildren()
        audioSession.close()
        answersStateStore.clear()
        updateUiState {
            copy(
                answers = emptyMap(),
                recordings = emptyMap(),
                showExitConfirmation = false
            )
        }
        emitSideEffect(ChallengeQuestionsContract.Effect.NavigateBack)
    }

    private fun requestRecording(questionId: Long, startImmediately: Boolean) {
        val state = uiState.value
        if (state.currentQuestion?.id != questionId || state.currentQuestion?.fileType != "MEDIA") return
        if (state.isSubmitting || state.recordings.values.any { it.isBusy || it.phase == AudioRecording.Phase.Recording } || uploadJobs[questionId]?.isActive == true) return
        emitSideEffect(
            ChallengeQuestionsContract.Effect.RequestMicrophone(
                questionId,
                startImmediately,
                audioSession.permissionRequested
            )
        )
    }

    private fun microphoneGranted(questionId: Long, startImmediately: Boolean) {
        if (!audioSession.isScreenActive || uiState.value.currentQuestion?.id != questionId || uiState.value.isSubmitting) return
        audioSession.permissionRequested = false
        if (startImmediately) {
            if (uiState.value.recordings.values.none { it.isBusy || it.phase == AudioRecording.Phase.Recording }) {
                audioSession.startRecording(questionId)
            }
        } else {
            audioSession.interrupt()
            val current = uiState.value.recordings[questionId] ?: AudioRecording()
            setAudio(
                questionId,
                current.copy(
                    phase = AudioRecording.Phase.Ready,
                    isPlaying = false,
                    isBusy = false,
                    positionMs = 0
                )
            )
        }
    }

    private fun setAudio(questionId: Long, audio: AudioRecording) {
        updateUiState { copy(recordings = recordings + (questionId to audio)) }
    }

    private fun audioError(message: Int) {
        emitSideEffect(
            ChallengeQuestionsContract.Effect.ShowMessage(
                UiText.StringResource(message),
                isError = true
            )
        )
    }

    private fun toggleAudioPlayback(questionId: Long) {
        val state = uiState.value
        if (!audioSession.isScreenActive || state.currentQuestion?.id != questionId || state.isSubmitting) return
        audioSession.togglePlayback(questionId)
    }

    private fun sendAudio(questionId: Long) {
        val state = uiState.value
        val audio = state.recordings[questionId] ?: return
        val uri = audio.uri ?: return
        if (state.currentQuestion?.id != questionId || audio.isBusy || audio.phase != AudioRecording.Phase.Review || state.isSubmitting || uploadJobs[questionId]?.isActive == true) return
        val error = validateRecording(audio.durationMs, audioSession.sizeBytes(uri))
        if (error != null) {
            audioError(
                when (error) {
                    Error.FileTooLarge -> R.string.challenge_audio_too_large
                    Error.WrongFormat -> R.string.challenge_audio_too_long
                    else -> R.string.challenge_audio_record_error
                }
            )
            return
        }
        audioSession.interrupt()
        val existing = state.answers[questionId] as? AnswerDraft.File
        if (existing?.uri == uri && !existing.hash.isNullOrBlank()) {
            if (state.currentQuestionIndex == state.questions.lastIndex) submitAnswers()
            return
        }
        submitRecordingId =
            questionId.takeIf { state.currentQuestionIndex == state.questions.lastIndex }
        startUpload(questionId, uri, isRecordedAudio = true)
    }

    override fun onCleared() {
        audioSession.close()
        super.onCleared()
    }

    private fun sendQuestionEvent() {
        val state = uiState.value
        if (state.currentQuestion == null) return
        val type =
            when (state.currentQuestion?.type) {
                QuestionType.RADIO,
                QuestionType.CHECK_BOX,
                QuestionType.IMAGE_CHOICE -> "multiple_choice"

                QuestionType.FILE -> "file_upload"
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
