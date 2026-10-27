package ir.kidzyland.story.viewmodel

import android.Manifest
import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RequiresPermission
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.auth.GetSavesMobileNumberUseCase
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.domain.usecases.challenge.GetActiveChallengeUseCase
import ir.kidzyland.domain.usecases.challenge.GetChallengeDetailUseCase
import ir.kidzyland.domain.usecases.challenge.GetChallengeQuestionsUseCase
import ir.kidzyland.domain.usecases.challenge.HasUserParticipatedInChallengeUseCase
import ir.kidzyland.domain.usecases.challenge.RemindNextChallengeUseCase
import ir.kidzyland.domain.usecases.challenge.SubmitAnswerUseCase
import ir.kidzyland.domain.usecases.challenge.UploadChallengeFileUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.profile.LogOutUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.model.FileReadStateUiModel
import ir.kidzyland.story.model.challenge.ChallengeAnswerItemUiModel
import ir.kidzyland.story.model.challenge.ChallengeAnswerUiModel
import ir.kidzyland.story.model.challenge.ChallengeQuestionUiModel
import ir.kidzyland.story.model.challenge.ChallengeUiModel
import ir.kidzyland.story.model.challenge.QuestionOptionUiModel
import ir.kidzyland.story.model.challenge.questionOptionToString
import ir.kidzyland.story.model.challenge.toDomain
import ir.kidzyland.story.model.challenge.toPresentation
import ir.kidzyland.story.model.profile.toPresentation
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.util.recordAudio.AudioRecorderManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ChallengeViewModel
@Inject
constructor(
    private val getActiveChallengeUseCase: GetActiveChallengeUseCase,
    private val getChallengeDetailUseCase: GetChallengeDetailUseCase,
    private val getChallengeQuestionsUseCase: GetChallengeQuestionsUseCase,
    private val hasUserParticipatedInChallengeUseCase: HasUserParticipatedInChallengeUseCase,
    private val remindNextChallengeUseCase: RemindNextChallengeUseCase,
    private val submitAnswerUseCase: SubmitAnswerUseCase,
    private val logOutUseCase: LogOutUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getSavesMobileNumberUseCase: GetSavesMobileNumberUseCase,
    // record audio
    private val uploadChallengeFileUseCase: UploadChallengeFileUseCase,
    private val recorderManager: AudioRecorderManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    enum class ChallengeState {
        CHALLENGE_DETAIL,
        CHALLENGE_SUMMERY,
        CHALLENGE_QUESTIONS,
        CHALLENGE_FILE,
    }

    var currentState: MutableLiveData<ChallengeState> = MutableLiveData()
    private var lastStates: MutableList<ChallengeState> = mutableListOf()

    var challengeId: Long? = null
        private set

    private var answers: MutableMap<Long, List<String>> = mutableMapOf()
    val selectedAnswerIds: MutableLiveData<Set<String>> = MutableLiveData(emptySet())
    val challengeDetail: MutableLiveData<ChallengeUiModel> = MutableLiveData()
    val challengeQuestions: MutableLiveData<List<ChallengeQuestionUiModel>> = MutableLiveData()
    val singleChallengeQuestions: MutableLiveData<ChallengeQuestionUiModel> = MutableLiveData()
    val toolbarName: MutableLiveData<String> = MutableLiveData()
    var questionNum: MutableLiveData<Int> = MutableLiveData(0)
    val isChallengeListEmpty: MutableLiveData<Boolean> = MutableLiveData(false)
    var isFirstQuestion: MutableLiveData<Boolean> = MutableLiveData(true)
    var isLastQuestion: MutableLiveData<Boolean> = MutableLiveData(false)
    var isSubmitAnswerSuccessful: MutableLiveData<Boolean> = MutableLiveData(false)
    var hasUserParticipated: MutableLiveData<Boolean> = MutableLiveData(false)
    var hasUnverifiedChild: MutableLiveData<Boolean> = MutableLiveData(false)
    var isChildLoginRequired: MutableLiveData<Boolean> = MutableLiveData(false)
    var isChallengeExpired: MutableLiveData<Boolean> = MutableLiveData(false)
    val challengeEnabled: MutableLiveData<Boolean> = MutableLiveData(true)
    var isAudioPlayed: MutableLiveData<Boolean> = MutableLiveData(false)
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()

    // record audio
    val isRecording = MutableLiveData(false)
    private var isMediaPlayerPrepared = false
    val audioPlayTimer: MutableLiveData<Int> = MutableLiveData()
    val audioDuration: MutableLiveData<Int> = MutableLiveData()
    private var pcmFile: File? = null
    private var wavFile: File? = null
    private var answerFile: File? = null
    private var mediaPlayer: MediaPlayer? = null
    var isFirstPlay: Boolean = true
        private set

    var isDeepLinkNavigation: Boolean = false
        private set

    private var playTimerJob: Job? = null

    // upload file
    var fileReadState: MutableLiveData<FileReadStateUiModel> = MutableLiveData()

    fun getRecorderManager() = recorderManager

    fun getSingleChallengeId() = singleChallengeQuestions.value?.id

    fun getMaxSizeBytes() =
        (challengeQuestions.value?.firstOrNull()?.maxFileSize?.times(1024))
            ?: (15 * 1024 * 1024).toLong()

    /** Navigation */
    private fun shouldCloseActivity() =
        currentState.value == ChallengeState.CHALLENGE_DETAIL ||
                currentState.value == ChallengeState.CHALLENGE_SUMMERY ||
                lastStates.isEmpty()

    fun isChallengeQuestionState() = currentState.value == ChallengeState.CHALLENGE_QUESTIONS

    fun isChallengeDetailState() = currentState.value == ChallengeState.CHALLENGE_DETAIL

    fun isChallengeFileState() = currentState.value == ChallengeState.CHALLENGE_FILE

    private fun changeState(newState: ChallengeState) {
        currentState.value?.let { lastStates.add(it) }
        currentState.value = newState
    }

    fun backToTheLastState() {
        try {
            if (shouldCloseActivity()) {
                closeActivity.value = true
                return
            }

            if (isChallengeQuestionState()) {
                questionNum.value = 0
                selectedAnswerIds.value = emptySet()
                answers.clear()
            }

            if (isChallengeFileState()) {
                questionNum.value = 0
                answers.clear()
                stopAudio()
                removeAudioAnswer()
            }

            currentState.value = lastStates.last()
            lastStates.removeAt(lastStates.lastIndex)
        } catch (e: Exception) {
        }
    }

    fun showChallengeDetail() {
        changeState(ChallengeState.CHALLENGE_DETAIL)
    }

    fun showChallengeSummery() {
        changeState(ChallengeState.CHALLENGE_SUMMERY)
    }

    fun showChallengeQuestions() {
        changeState(ChallengeState.CHALLENGE_QUESTIONS)
    }

    fun showChallengeFileQuestion() {
        changeState(ChallengeState.CHALLENGE_FILE)
    }

    init {
        checkChallengeEnabled()
    }

    private fun checkChallengeEnabled() {
        viewModelScope.launch {
            val enabled =
                when (val result = getRemoteConfigUseCase(BuildConfig.VERSION_CODE)) {
                    is Result.Success -> result.data.challengeEnable
                    is Result.Error -> true
                }
            challengeEnabled.value = enabled
            if (enabled) getLastActiveChallenge()
        }
    }

    /** Read file state */
    private fun setReadFileState(state: FileReadStateUiModel) {
        fileReadState.value = state
    }

    fun onFileReadCanceled() {
        setReadFileState(FileReadStateUiModel.Canceled)
    }

    fun onFileReadStart() {
        setReadFileState(FileReadStateUiModel.Start)
    }

    fun onFileReadError(message: String) {
        setReadFileState(FileReadStateUiModel.Error(message))
    }

    fun onFileReadCompleted(data: ByteArray) {
        setReadFileState(FileReadStateUiModel.Completed(data))
    }

    fun onFileReadProgress(percent: Int, bytesRead: Long, totalSize: Long) {
        setReadFileState(FileReadStateUiModel.Progress(percent, bytesRead, totalSize))
    }

    /** Set data */
    fun setChallengeId(entityId: Long) {
        challengeId = entityId
        getChallengeDetail()
    }

    fun setDeepLinkNavigation(isDeepLinkNavigation: Boolean) {
        this.isDeepLinkNavigation = isDeepLinkNavigation
    }

    fun setAnswerFile(audio: File) {
        answerFile = audio
    }

    private fun updateChallengeState(challenge: ChallengeUiModel) {
        challengeDetail.value = challenge
        challengeId = challenge.entityId
        toolbarName.value = challenge.name.orEmpty()
    }

    private fun navigateBasedOnChallenge(challenge: ChallengeUiModel) {
        if (challenge.expired) {
            showChallengeSummery()
            sendChallengeWinnerShowEvent()
            stopLoading()
        } else {
            sendChallengeDetailShowEvent()
            hasUserParticipatedInChallenge()
            checkChallengeEndTime()
        }
    }

    private fun checkChallengeEndTime() {
        if (!isChallengeDetailState()) return

        val targetTime = challengeDetail.value?.toDateTime ?: return

        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()

                if (now >= targetTime) {
                    isChallengeExpired.value = true
                    break
                }

                delay(1000)
            }
        }
    }

    /** Api */
    private fun getLastActiveChallenge() {
        if (isLoading()) return
        viewModelScope.launch {
            startLoading()
            when (val result = getActiveChallengeUseCase()) {
                is Result.Success -> {
                    val data = result.data.toPresentation()
                    updateChallengeState(data)
                    navigateBasedOnChallenge(data)
                }

                is Result.Error -> {
                    stopLoading()
                    if (result.error == Error.EmptyResult) isChallengeListEmpty.value = true
                    else {
                        sendChallengeErrorEvent(result.error.message ?: "")
                        handleError(result.error)
                    }
                }
            }
        }
    }

    private fun getChallengeDetail() {
        challengeId ?: return
        viewModelScope.launch {
            startLoading()
            when (val result = getChallengeDetailUseCase(challengeId!!)) {
                is Result.Success -> {
                    val data = result.data.toPresentation()
                    updateChallengeState(data)
                    navigateBasedOnChallenge(data)
                }

                is Result.Error -> {
                    stopLoading()
                    sendChallengeErrorEvent(result.error.message ?: "")
                    handleError(result.error)
                }
            }
        }
    }

    private fun hasUserParticipatedInChallenge(isAfterSubmitAnswer: Boolean = false) {
        challengeId ?: return
        viewModelScope.launch {
            when (val result = hasUserParticipatedInChallengeUseCase(challengeId!!)) {
                is Result.Success -> {
                    hasUserParticipated.value = result.data
                }

                is Result.Error -> {
                    sendChallengeErrorEvent(result.error.message ?: "")
                }
            }
            if (!isAfterSubmitAnswer) showChallengeDetail()
            stopLoading()
        }
    }

    fun checkUserCanParticipateInChallenge() {
        if (challengeEnabled.value == false) return
        if (isLoading()) return
        getUserProfileUseCase()
            .onEach { result ->
                if (result == null) {
                    handleError(Error.NotLoggedIn)
                    return@onEach
                }
                val data = result.toPresentation()
                when {
                    data.isParentLoggedIn() -> getAuthorizedChildren()
                    data.isChildLoggedIn() && data.isAuthorized -> {
                        isChildLoginRequired.value = false
                        getChallengeQuestions()
                    }

                    data.isChildLoggedIn() && !data.isAuthorized -> hasUnverifiedChild.value = true
                }
            }
            .launchIn(viewModelScope)
    }

    private fun getAuthorizedChildren() {
        viewModelScope.launch {
            startLoading()
            when (val result = getAuthorizedChildrenUseCase()) {
                is Result.Success -> {
                    isChildLoginRequired.value = true
                }

                is Result.Error -> {
                    if (result.error == Error.EmptyResult) hasUnverifiedChild.value = true
                    else {
                        sendChallengeErrorEvent(result.error.message ?: "")
                        handleError(result.error)
                    }
                }
            }
            stopLoading()
        }
    }

    private fun getChallengeQuestions() {
        challengeId ?: return
        viewModelScope.launch {
            questionNum.value = 0
            answers.clear()
            startLoading()
            when (val result = getChallengeQuestionsUseCase(challengeId!!)) {
                is Result.Success -> {
                    val data = result.data.map { it.toPresentation() }
                    challengeQuestions.value = data
                    data.firstOrNull()?.let { singleChallengeQuestions.value = it }

                    if (singleChallengeQuestions.value?.type == QuestionOptionUiModel.File) {
                        clearLocalRecordingStateForNewAttempt()
                        onFileReadCanceled()
                        showChallengeFileQuestion()
                    } else {
                        showChallengeQuestions()
                        checkQuestionPosition()
                    }
                }

                is Result.Error -> {
                    sendChallengeErrorEvent(result.error.message ?: "")
                    handleError(result.error)
                }
            }
            stopLoading()
        }
    }

    private fun clearLocalRecordingStateForNewAttempt() {
        removeAudioAnswer()
    }

    fun remindNextChallenge() {
        // Disabled: "Remind Me Next One" API flow is temporarily turned off with the button.
        // if (isLoading()) return
        // viewModelScope.launch {
        //     startLoading()
        //     when (val result = remindNextChallengeUseCase()) {
        //         is Result.Success -> {
        //             messageEvent.postValue(MessageEvent(text = result.data))
        //         }
        //
        //         is Result.Error -> {
        //             sendChallengeErrorEvent(result.error.message ?: "")
        //             handleError(result.error)
        //         }
        //     }
        //     stopLoading()
        // }
    }

    fun uploadAnswerFile() {
        if (isLoading()) return
        answerFile ?: return
        getSingleChallengeId() ?: return
        sendChallengeStartEvent(
            questionType = QuestionOptionUiModel.File.questionOptionToString(),
            progressStep = 1,
        )

        viewModelScope.launch {
            startLoading()
            uploadChallengeFileUseCase(answerFile!!).collect { result ->
                when (result) {
                    is Result.Success -> {
                        result.data.hash?.let { hash ->
                            answers[getSingleChallengeId()!!] = mutableListOf(hash)
                            submitAnswer()
                            sendChallengeStartEvent(
                                questionType =
                                    singleChallengeQuestions.value?.type?.questionOptionToString()
                                        ?: "file",
                                progressStep = 1,
                            )
                        }
                    }

                    is Result.Error -> {
                        sendChallengeErrorEvent(result.error.message ?: "")
                        handleError(result.error)
                    }
                }
            }
            stopLoading()
        }
    }

    fun submitAnswer() {
        val challengeId = challengeId ?: return
        if (answers.isEmpty()) return

        viewModelScope.launch {
            startLoading()

            val answerItems =
                answers.flatMap { (questionId, answerList) ->
                    answerList.map { answer ->
                        ChallengeAnswerItemUiModel(questionId = questionId, answer = answer)
                    }
                }

            val answerData =
                ChallengeAnswerUiModel(
                    challengeEntityId = challengeId,
                    answers = answerItems,
                    mobile = getSavesMobileNumberUseCase().orEmpty(),
                )
                    .toDomain()

            when (val result = submitAnswerUseCase(answerData)) {
                is Result.Success -> {
                    isSubmitAnswerSuccessful.value = true
                    hasUserParticipatedInChallenge(true)
                    messageEvent.postValue(
                        MessageEvent(textRes = R.string.challenge_submit_answer_success_text)
                    )
                    sendChallengeAnswerSubmitEvent()
                    backToTheLastState()
                }

                is Result.Error -> {
                    sendChallengeErrorEvent(result.error.message ?: "")
                    handleError(result.error)
                }
            }

            stopRecording()
        }
    }

    fun handleNextQuestionClick(userAnswer: MutableList<String>) {
        viewModelScope.launch {
            val questions = challengeQuestions.value ?: return@launch
            val index = questionNum.value ?: return@launch
            val currentQuestion = questions[index]

            answers[currentQuestion.id] = userAnswer.toMutableList()

            if (index >= questions.lastIndex) return@launch

            sendChallengeStartEvent(
                questionType = currentQuestion.type.questionOptionToString(),
                progressStep = index + 1,
            )

            questionNum.value = index + 1
            checkQuestionPosition()
            selectedAnswerIds.value = emptySet()
            singleChallengeQuestions.value = questions[questionNum.value!!]
            updateSelectedAnswerIds()
        }
    }

    fun handlePreviousQuestionClick() {
        viewModelScope.launch {
            val questions = challengeQuestions.value ?: return@launch
            val index = questionNum.value ?: return@launch

            if (index == 0) return@launch

            questionNum.value = index - 1
            checkQuestionPosition()
            singleChallengeQuestions.value = questions[questionNum.value!!]
            updateSelectedAnswerIds()
        }
    }

    private fun updateSelectedAnswerIds() {
        val questionId = singleChallengeQuestions.value?.id
        selectedAnswerIds.value = questionId?.let { answers[it]?.toSet() } ?: emptySet()
    }

    private fun checkQuestionPosition() {
        isFirstQuestion.value = questionNum.value == 0
        isLastQuestion.value = questionNum.value == challengeQuestions.value!!.size - 1
    }

    fun logout() {
        if (isLoading()) return

        viewModelScope.launch {
            startLoading()
            when (val result = logOutUseCase()) {
                is Result.Success -> userLoggedOut.value = true

                is Result.Error -> handleError(result.error)
            }
            stopLoading()
        }
    }

    // record audio
    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startRecording(context: Context) {
        removeAudioAnswer()
        stopAudio()
        pcmFile = File(context.cacheDir, "rec_${System.currentTimeMillis()}.pcm")
        pcmFile?.let { pcmFile ->
            recorderManager.startRecording(
                outputFile = pcmFile,
                maxSizeBytes = getMaxSizeBytes(),
            ) { error ->
                sendChallengeErrorEvent(error)
                errorEvent.value = ErrorEvent(textRes = R.string.error_server_unknown)
            }
            isRecording.value = true
        }
    }

    fun stopRecording() {
        pcmFile?.let {
            wavFile = recorderManager.stopRecording(it)
            pcmFile = null
            wavFile?.let { wavFile ->
                setAnswerFile(wavFile)
                isRecording.value = false
            }
        }
    }

    fun pauseRecording() {
        recorderManager.pauseRecording()
    }

    fun resumeRecording() {
        recorderManager.resumeRecording()
    }

    private fun playAudio(onComplete: (() -> Unit)? = null) {
        wavFile ?: return
        stopAudio()
        mediaPlayer =
            MediaPlayer().apply {
                setDataSource(wavFile!!.absolutePath)
                setOnPreparedListener { mp ->
                    isMediaPlayerPrepared = true
                    audioDuration.value = mp.duration
                    isFirstPlay = false
                    start()
                    startPlayTimer()
                    isAudioPlayed.value = true
                }
                setOnCompletionListener {
                    playTimerJob?.cancel()
                    isFirstPlay = true
                    isMediaPlayerPrepared = false
                    isAudioPlayed.value = false
                    onComplete?.invoke()
                }
                prepareAsync()
            }
    }

    private fun startPlayTimer() {
        playTimerJob?.cancel()
        playTimerJob =
            viewModelScope.launch {
                while (isActive && mediaPlayer?.isPlaying == true) {
                    audioPlayTimer.postValue(mediaPlayer?.currentPosition ?: 0)
                    delay(80)
                }
            }
    }

    private fun pauseAudio() {
        if (isMediaPlayerPrepared && mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            playTimerJob?.cancel()
            isAudioPlayed.value = false
        }
    }

    fun seekToSelectedPosition(position: Float) {
        val duration = mediaPlayer?.duration ?: return
        val seekTo = (position * duration).toInt()
        mediaPlayer?.seekTo(seekTo)
    }

    private fun resumeAudio() {
        if (isMediaPlayerPrepared && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
            isAudioPlayed.value = true
            startPlayTimer()
        }
    }

    fun stopAudio() {
        playTimerJob?.cancel()
        playTimerJob = null
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        isFirstPlay = true
        isAudioPlayed.postValue(false)
        isMediaPlayerPrepared = false
    }

    fun handlePlayOrPauseClick() {
        if (isFirstPlay) {
            playAudio()
            return
        }
        mediaPlayer ?: return
        if (mediaPlayer!!.isPlaying) pauseAudio() else resumeAudio()
    }

    fun removeAudioAnswer() {
        recorderManager.stopRecodingBeforeListening()
        recorderManager.resetObservableState()
        stopAudio()
        wavFile = null
        pcmFile = null
        mediaPlayer = null
        audioPlayTimer.value = 0
        audioDuration.value = 0
        isRecording.value = false
        answerFile = null
    }

    private fun sendChallengeDetailShowEvent() {
        sendEventUseCase(
            AppAnalyticsEvents.ChallengeDetailView(
                challengeTitle = challengeDetail.value?.name ?: "",
                isActive = challengeDetail.value?.expired?.not() ?: false,
                isStart =
                    ((System.currentTimeMillis() >= (challengeDetail.value?.fromDateTime ?: 0L))),
                entryPoint = AppAnalyticsEvents.SourceScreens.NAVIGATION,
            )
        )
    }

    private fun sendChallengeStartEvent(questionType: String, progressStep: Int) {
        sendEventUseCase(
            AppAnalyticsEvents.ChallengeStart(
                challengeTitle = challengeDetail.value?.name ?: "",
                questionType = questionType,
                progressStep = progressStep,
            )
        )
    }

    private fun sendChallengeAnswerSubmitEvent() {
        sendEventUseCase(
            AppAnalyticsEvents.ChallengeAnswerSubmit(challengeDetail.value?.name ?: "")
        )
    }

    private fun sendChallengeErrorEvent(error: String) {
        sendEventUseCase(AppAnalyticsEvents.ChallengeError(error))
    }

    private fun sendChallengeWinnerShowEvent() {
        sendEventUseCase(AppAnalyticsEvents.ChallengeWinnerShow)
    }
}
