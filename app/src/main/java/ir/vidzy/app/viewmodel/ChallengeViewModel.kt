package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.ChallengeAnswerItemUiModel
import ir.vidzy.app.model.ChallengeAnswerUiModel
import ir.vidzy.app.model.ChallengeQuestionUiModel
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.app.model.QuestionOptionUiModel
import ir.vidzy.app.model.questionOptionToString
import ir.vidzy.app.model.toDomain
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.extension.getCurrentTimeMillis
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ChallengeDisplayType
import ir.vidzy.domain.usecase.authentication.LogoutUseCase
import ir.vidzy.domain.usecase.challenge.GetChallengeDetailUseCase
import ir.vidzy.domain.usecase.challenge.GetChallengeQuestionsUseCase
import ir.vidzy.domain.usecase.challenge.HasUserParticipatedInChallengeUseCase
import ir.vidzy.domain.usecase.challenge.RegisterAnswerUseCase
import ir.vidzy.domain.usecase.challenge.RemindNextChallengeUseCase
import ir.vidzy.domain.usecase.general.GetRemoteConfigUseCase
import ir.vidzy.domain.usecase.profile.GetAuthorizedChildrenUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class ChallengeViewModel
@Inject
constructor(
    private val getChallengeDetailUseCase: GetChallengeDetailUseCase,
    private val remindNextChallengeUseCase: RemindNextChallengeUseCase,
    private val getChallengeQuestionsUseCase: GetChallengeQuestionsUseCase,
    private val registerAnswerUseCase: RegisterAnswerUseCase,
    private val hasUserParticipatedInChallengeUseCase: HasUserParticipatedInChallengeUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val sendEventUseCase: ISendEventUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : BaseViewModel() {

    companion object {
        private const val SUBMIT_ANSWER_SUCCESSFULLY = "submit_successful"
        private const val SUBMIT_ANSWER_FAILED = "submit_failed"
        private const val TAG_NEXT = "ChallengeNext"
    }

    enum class ChallengeState {
        CHALLENGE_DETAIL,
        CHALLENGE_SUMMERY,
        CHALLENGE_QUESTIONS_CARD,
        CHALLENGE_QUESTIONS_CLASSIC,
    }

    var currentState: MutableLiveData<ChallengeState> = MutableLiveData()
    private var lastStates: MutableList<ChallengeState> = mutableListOf()

    var challengeId: Long? = null
        private set

    val challengeDetail: MutableLiveData<ChallengeUiModel> = MutableLiveData()
    val challengeQuestions: MutableLiveData<List<ChallengeQuestionUiModel>> = MutableLiveData()
    val singleChallengeQuestions: MutableLiveData<ChallengeQuestionUiModel> = MutableLiveData()
    val toolbarName: MutableLiveData<String> = MutableLiveData()
    var questionNum: MutableLiveData<Int> = MutableLiveData(0)
    var isSubmitAnswerSuccessful: MutableLiveData<Boolean> = MutableLiveData(false)
    var isFirstQuestion: MutableLiveData<Boolean> = MutableLiveData(true)
    var isLastQuestion: MutableLiveData<Boolean> = MutableLiveData(false)
    var hasUserParticipated: MutableLiveData<Boolean> = MutableLiveData(false)
    var hasUnverifiedChild: MutableLiveData<Boolean> = MutableLiveData(false)
    var isChildLoginRequired: MutableLiveData<Boolean> = MutableLiveData(false)
    var isChallengeExpired: MutableLiveData<Boolean> = MutableLiveData(false)
    val challengeEnabled: MutableLiveData<Boolean> = MutableLiveData()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val invalidTextQuestionId: MutableLiveData<Long?> = MutableLiveData()

    private val answers: MutableMap<Long, MutableList<String>> = mutableMapOf()
    val selectedAnswerIds: MutableLiveData<Set<String>> = MutableLiveData(emptySet())
    private var displayType: ChallengeDisplayType? = null

    /** Navigation */
    private fun shouldCloseActivity() =
        currentState.value == ChallengeState.CHALLENGE_DETAIL ||
                currentState.value == ChallengeState.CHALLENGE_SUMMERY

    fun isChallengeQuestionState() =
        currentState.value == ChallengeState.CHALLENGE_QUESTIONS_CARD ||
                currentState.value == ChallengeState.CHALLENGE_QUESTIONS_CLASSIC

    fun isChallengeDetailState() = currentState.value == ChallengeState.CHALLENGE_DETAIL

    private fun changeState(newState: ChallengeState) {
        currentState.value?.let { lastStates.add(it) }
        currentState.value = newState
    }

    fun backToTheLastState() {
        try {
            if (isChallengeQuestionState()) {
                questionNum.value = 0
                selectedAnswerIds.value = emptySet()
                answers.clear()
            }

            if (shouldCloseActivity()) {
                closeActivity.value = true
                return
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

    fun showChallengeQuestionsCard() {
        changeState(ChallengeState.CHALLENGE_QUESTIONS_CARD)
    }

    fun showChallengeQuestionsClassic() {
        changeState(ChallengeState.CHALLENGE_QUESTIONS_CLASSIC)
    }

    /** Set data */
    fun setChallengeId(entityId: Long) {
        challengeId = entityId
        checkChallengeEnabled { getChallengeDetail() }
    }

    fun setChallengeDataAndShowDetail(challenge: ChallengeUiModel?) {
        if (challenge == null) return

        checkChallengeEnabled {
            updateChallengeState(challenge)
            navigateBasedOnChallenge(challenge)
        }
    }

    private fun checkChallengeEnabled(onEnabled: () -> Unit) {
        viewModelScope.launch {
            val enabled =
                when (
                    val result =
                        getRemoteConfigUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR)
                ) {
                    is Result.Success -> false
                    is Result.Error -> true
                }

            challengeEnabled.value = enabled
            if (enabled) onEnabled()
        }
    }

    private fun updateChallengeState(challenge: ChallengeUiModel) {
        challengeDetail.value = challenge
        challengeId = challenge.entityId
        toolbarName.value = challenge.name.orEmpty()
        displayType = challenge.displayType
    }

    private fun navigateBasedOnChallenge(challenge: ChallengeUiModel) {
        if (challenge.expired) {
            showChallengeSummery()
            sendChallengeWinnerShowEvent()
        } else {
            hasUserParticipatedInChallenge()
            checkChallengeEndTime()
            sendChallengeDetailShowEvent()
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
                    sendChallengeErrorEvent(result.error.message ?: "")
                    handleError(result.error)
                }
            }
            stopLoading()
        }
    }

    private fun hasUserParticipatedInChallenge(isAfterSubmitAnswer: Boolean = false) {
        challengeId ?: return

        viewModelScope.launch {
            startLoading()
            when (val result = hasUserParticipatedInChallengeUseCase(challengeId!!)) {
                is Result.Success -> {
                    hasUserParticipated.value = result.data
                }

                is Result.Error -> {
                    sendChallengeErrorEvent(result.error.message ?: "")
                }
            }
            stopLoading()
            if (!isAfterSubmitAnswer) showChallengeDetail()
        }
    }

    fun remindChallengeMe() {
        // Disabled by product request: "Remind Me Next One" button is hidden, so its API path
        // is intentionally disabled to prevent accidental invocation from this feature flow.
        // viewModelScope.launch {
        //     startLoading()
        //     when (val result = remindNextChallengeUseCase()) {
        //         is Result.Success -> {
        //             showSuccess(result.data)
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

    fun checkUserCanParticipateInChallenge() {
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
            startLoading()
            when (val result = getChallengeQuestionsUseCase(challengeId!!)) {
                is Result.Success -> {
                    val data = result.data.map { it.toPresentation() }
                    challengeQuestions.value = data
                    data.firstOrNull()?.let { singleChallengeQuestions.value = it }
                    questionNum.value = 0
                    answers.clear()

                    if (displayType == ChallengeDisplayType.CARD) {
                        showChallengeQuestionsCard()
                        checkQuestionPosition()
                    } else showChallengeQuestionsClassic()
                }

                is Result.Error -> {
                    sendChallengeErrorEvent(result.error.message ?: "")
                    handleError(result.error)
                }
            }
            stopLoading()
        }
    }

    fun registerAnswer() {
        val challengeId = challengeId ?: return
        if (answers.isEmpty()) return

        viewModelScope.launch {
            startLoading()
            val answerItems = answers.flatMap { (questionId, answerList) ->
                answerList.map { answer ->
                    ChallengeAnswerItemUiModel(questionId = questionId, answer = answer)
                }
            }

            val answerData =
                ChallengeAnswerUiModel(challengeEntityId = challengeId, answers = answerItems)
                    .toDomain()

            when (val result = registerAnswerUseCase(answerData)) {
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
            stopLoading()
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
            val index = questionNum.value ?: return@launch
            val questions = challengeQuestions.value ?: return@launch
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

    fun addAnswerToList(userAnswer: MutableList<Pair<String, Long>>) {
        var counter = 0
        userAnswer.forEach { (answerId, questionId) ->
            val currentAnswers = answers[questionId] ?: mutableListOf()
            val isFirstAnswerForThisQuestion = currentAnswers.isEmpty()
            if (answerId !in currentAnswers) {
                currentAnswers.add(answerId)
            }
            if (isFirstAnswerForThisQuestion) {
                counter += 1

                sendChallengeStartEvent(
                    questionType =
                        challengeQuestions.value
                            ?.find { it.id == questionId }
                            ?.type
                            ?.questionOptionToString() ?: "",
                    progressStep = counter,
                )
            }
            answers[questionId] = currentAnswers
        }
    }

    fun validateCurrentQuestionTextAnswer(userAnswer: MutableList<String>): Boolean {
        val currentQuestion = singleChallengeQuestions.value ?: return true
        return validateTextAnswerForQuestion(
            question = currentQuestion,
            answer = userAnswer.firstOrNull().orEmpty(),
        )
    }

    fun validateClassicTextAnswers(userAnswers: MutableList<Pair<String, Long>>): Boolean {
        val questions = challengeQuestions.value ?: return true

        for (question in questions) {
            val isTextQuestion =
                question.type == QuestionOptionUiModel.TextBox ||
                        question.type == QuestionOptionUiModel.TextArea
            if (!isTextQuestion) continue

            val answer = userAnswers.firstOrNull { it.second == question.id }?.first.orEmpty()
            if (!validateTextAnswerForQuestion(question, answer)) return false
        }

        return true
    }

    private fun validateTextAnswerForQuestion(
        question: ChallengeQuestionUiModel,
        answer: String,
    ): Boolean {
        val isTextQuestion =
            question.type == QuestionOptionUiModel.TextBox ||
                    question.type == QuestionOptionUiModel.TextArea
        if (!isTextQuestion) return true

        val maxLength =
            question.validator?.maxLength
                ?: if (question.type == QuestionOptionUiModel.TextBox) 45 else 500
        val minLength = question.validator?.minLength
        val regex = question.validator?.regex

        val isMaxLengthValid = answer.length <= maxLength
        val isMinLengthValid = minLength?.let { answer.length >= it } ?: true
        val isRegexValid =
            if (regex.isNullOrEmpty()) true
            else runCatching { Regex(regex).matches(answer) }.getOrElse { true }

        if (isMaxLengthValid && isMinLengthValid && isRegexValid) return true

        errorEvent.value = R.string.challenge_invalid_input_error.toErrorEvent()
        invalidTextQuestionId.value = null
        invalidTextQuestionId.value = question.id
        return false
    }

    private fun checkQuestionPosition() {
        isFirstQuestion.value = questionNum.value == 0
        isLastQuestion.value = questionNum.value == challengeQuestions.value!!.size - 1
    }

    private fun MutableList<String>.toPairMutableList(id: Long): MutableList<Pair<String, Long>> {
        val data: MutableList<Pair<String, Long>> = mutableListOf()
        this.forEach { data.add(Pair(it, id)) }
        return data
    }

    /** Log out */
    fun logout() {
        if (isLoading()) return

        viewModelScope.launch {
            startLoading()
            when (val result = logoutUseCase()) {
                is Result.Success -> userLoggedOut.value = true

                is Result.Error -> handleError(result.error)
            }
            stopLoading()
        }
    }

    /** event */
    private fun sendChallengeDetailShowEvent() {
        sendEventUseCase(
            AppAnalyticsEvents.ChallengeDetailView(
                challengeTitle = challengeDetail.value?.name ?: "",
                isActive = challengeDetail.value?.expired?.not() ?: false,
                isStart = ((getCurrentTimeMillis >= (challengeDetail.value?.fromDateTime ?: 0L))),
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
