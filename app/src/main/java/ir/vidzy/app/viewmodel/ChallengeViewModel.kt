package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.ChallengeAnswerItemModel
import ir.vidzy.app.model.ChallengeAnswerModel
import ir.vidzy.app.model.ChallengeModel
import ir.vidzy.app.model.ChallengeQuestionModel
import ir.vidzy.app.model.questionTypeToString
import ir.vidzy.app.model.toDomain
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DisplayType
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.GetAuthorizedChildrenUseCase
import ir.vidzy.domain.usecase.GetUserProfileUseCase
import ir.vidzy.domain.usecase.challenge.GetChallengeDetailUseCase
import ir.vidzy.domain.usecase.challenge.GetChallengeQuestionsUseCase
import ir.vidzy.domain.usecase.challenge.HasUserParticipatedInChallengeUseCase
import ir.vidzy.domain.usecase.challenge.RegisterAnswerUseCase
import ir.vidzy.domain.usecase.challenge.RemindNextChallengeUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val getChallengeDetailUseCase: GetChallengeDetailUseCase,
    private val remindNextChallengeUseCase: RemindNextChallengeUseCase,
    private val getChallengeQuestionsUseCase: GetChallengeQuestionsUseCase,
    private val registerAnswerUseCase: RegisterAnswerUseCase,
    private val hasUserParticipatedInChallengeUseCase: HasUserParticipatedInChallengeUseCase,
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    enum class ChallengeState {
        CHALLENGE_DETAIL, CHALLENGE_SUMMERY, CHALLENGE_QUESTIONS_CARD, CHALLENGE_QUESTIONS_CLASSIC
    }

    var currentState: MutableLiveData<ChallengeState> = MutableLiveData()
    private var lastStates: MutableList<ChallengeState> = mutableListOf()

    var challengeId: Long? = null
        private set

    val challengeDetail: MutableLiveData<ChallengeModel> = MutableLiveData()
    val challengeQuestions: MutableLiveData<List<ChallengeQuestionModel>> = MutableLiveData()
    val singleChallengeQuestions: MutableLiveData<ChallengeQuestionModel> = MutableLiveData()
    val toolbarName: MutableLiveData<String> = MutableLiveData()
    var questionNum: MutableLiveData<Int> = MutableLiveData(0)
    var isSubmitAnswerSuccessful: MutableLiveData<Boolean> = MutableLiveData(false)
    var isFirstQuestion: MutableLiveData<Boolean> = MutableLiveData(true)
    var isLastQuestion: MutableLiveData<Boolean> = MutableLiveData(false)
    var hasUserParticipated: MutableLiveData<Boolean> = MutableLiveData(false)
    var hasUnverifiedChild: MutableLiveData<Boolean> = MutableLiveData(false)
    var isChildLoginRequired: MutableLiveData<Boolean> = MutableLiveData(false)
    var isChallengeExpired: MutableLiveData<Boolean> = MutableLiveData(false)
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()

    private val answers: MutableMap<Long, MutableList<String>> = mutableMapOf()
    val selectedAnswerIds: MutableLiveData<Set<String>> = MutableLiveData(emptySet())
    private var displayType: DisplayType? = null


    /** Navigation */

    private fun shouldCloseActivity() =
        currentState.value == ChallengeState.CHALLENGE_DETAIL || currentState.value == ChallengeState.CHALLENGE_SUMMERY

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

    /** Set data*/
    fun setChallengeId(entityId: Long) {
        challengeId = entityId
        getChallengeDetail()
    }

    fun setChallengeDataAndShowDetail(challenge: ChallengeModel?) {
        if (challenge == null)
            return

        sendChallengeViewDetailEvent(entryPoint = "navigation", challenge)
        updateChallengeState(challenge)
        navigateBasedOnChallenge(challenge)
    }

    private fun updateChallengeState(challenge: ChallengeModel) {
        challengeDetail.value = challenge
        challengeId = challenge.entityId
        toolbarName.value = challenge.name.orEmpty()
        displayType = challenge.displayType
    }

    private fun navigateBasedOnChallenge(challenge: ChallengeModel) {
        if (challenge.expired) {
            showChallengeSummery()
            sendChallengeWinnerPageViewedEvent()
        } else {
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

    /**
     * Api
     */

    private fun getChallengeDetail() {
        challengeId ?: return

        viewModelScope.launch {
            startLoading()
            when (val result = getChallengeDetailUseCase(challengeId!!)) {
                is Result.Success -> {
                    val data = result.data.toPresentation()
                    sendChallengeViewDetailEvent("deep_link", data)
                    updateChallengeState(data)
                    navigateBasedOnChallenge(data)
                }

                is Result.Error -> {
                    sendChallengeErrorsEvent(result.error.message ?: "")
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
                    sendChallengeErrorsEvent(result.error.message ?: "")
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
        //             sendChallengeErrorsEvent(result.error.message ?: "")
        //             handleError(result.error)
        //         }
        //     }
        //     stopLoading()
        // }
    }

    fun checkUserCanParticipateInChallenge() {
        getUserProfileUseCase().onEach { result ->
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

                data.isChildLoggedIn() && !data.isAuthorized -> hasUnverifiedChild.value =
                    true
            }
        }.launchIn(viewModelScope)
    }

    private fun getAuthorizedChildren() {
        viewModelScope.launch {
            startLoading()
            when (val result = getAuthorizedChildrenUseCase()) {
                is Result.Success -> {
                    isChildLoginRequired.value = true
                }

                is Result.Error -> {
                    if (result.error == Error.EmptyResult)
                        hasUnverifiedChild.value = true
                    else {
                        sendChallengeErrorsEvent(result.error.message ?: "")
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

                    if (displayType == DisplayType.CARD) {
                        showChallengeQuestionsCard()
                        checkQuestionPosition()
                    } else showChallengeQuestionsClassic()
                    sendChallengeViewQuestionsEvent(challengeDetail.value?.name ?: "")
                }

                is Result.Error -> {
                    sendChallengeErrorsEvent(result.error.message ?: "")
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
                    ChallengeAnswerItemModel(
                        questionId = questionId,
                        answer = answer
                    )
                }
            }

            val answerData = ChallengeAnswerModel(
                challengeEntityId = challengeId,
                answers = answerItems
            ).toDomain()

            when (val result = registerAnswerUseCase(answerData)) {
                is Result.Success -> {
                    isSubmitAnswerSuccessful.value = true
                    hasUserParticipatedInChallenge(true)
                    messageEvent.postValue(MessageEvent(textRes = R.string.challenge_submit_answer_success_text))
                    sendChallengeSubmitAnswerEvent()

                    backToTheLastState()
                }

                is Result.Error -> {
                    sendChallengeErrorsEvent(result.error.message ?: "")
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

            sendChallengeStartAnswerEvent(
                challengeTitle = challengeDetail.value?.name ?: "",
                questionType = currentQuestion.type.questionTypeToString(),
                progressStep = index + 1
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
        selectedAnswerIds.value =
            questionId?.let { answers[it]?.toSet() } ?: emptySet()
    }

    fun addAnswerToList(userAnswer: MutableList<Pair<String, Long>>) {
        var questionNumber = 0
        userAnswer.forEach { (answerId, questionId) ->

            val currentAnswers = answers[questionId] ?: mutableListOf()
            if (answerId !in currentAnswers) {
                currentAnswers.add(answerId)
            }
            val currentQuestionType = challengeQuestions.value!![questionNumber].type.questionTypeToString()
            questionNumber += 1
            sendChallengeStartAnswerEvent(
                challengeTitle = challengeDetail.value?.name ?: "",
                questionType = currentQuestionType,
                progressStep = questionNumber
            )

            answers[questionId] = currentAnswers
        }
    }

    private fun checkQuestionPosition() {
        isFirstQuestion.value = questionNum.value == 0
        isLastQuestion.value = questionNum.value == challengeQuestions.value!!.size - 1
    }
    /**
     * Log out
     */
    fun logout() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()
            when (val result = authRepositoryUseCase.revokeToken()) {
                is Result.Success -> userLoggedOut.value = true

                is Result.Error -> handleError(result.error)
            }
            stopLoading()
        }
    }

    /**
     * event
     */

    private fun sendChallengeViewDetailEvent(entryPoint: String, challenge: ChallengeModel) {
        eventManager.challengeViewDetailEvent(
            challengeTitle = challenge.name ?: "",
            isExpired = challenge.expired,
            entryPoint = entryPoint
        )
    }

    private fun sendChallengeViewQuestionsEvent(challengeTitle: String) {
        eventManager.challengeViewQuestionsEvent(challengeTitle)
    }

    private fun sendChallengeStartAnswerEvent(
        challengeTitle: String,
        questionType: String,
        progressStep: Int
    ) {
        eventManager.challengeStartAnswerEvent(challengeTitle, questionType, progressStep)
    }

    private fun sendChallengeSubmitAnswerEvent() {
        eventManager.challengeSubmitAnswerEvent(challengeDetail.value?.name ?: "")
    }

    private fun sendChallengeErrorsEvent(errorMessage: String) {
        eventManager.challengeErrorsEvent(errorMessage)
    }

    private fun sendChallengeWinnerPageViewedEvent() {
        eventManager.challengeWinnerPageViewedEvent()
    }

}