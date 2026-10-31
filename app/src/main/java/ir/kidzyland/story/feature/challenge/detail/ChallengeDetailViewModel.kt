package ir.kidzyland.story.feature.challenge.detail

import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.challenge.GetChallengeDetailUseCase
import ir.kidzyland.domain.usecases.challenge.HasUserParticipatedInChallengeUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeDetailStatus
import ir.kidzyland.story.feature.challenge.detail.model.toPresentation
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ChallengeDetailViewModel.Factory::class)
class ChallengeDetailViewModel @AssistedInject constructor(
    @Assisted private val challengeId: Long,
    private val getChallengeDetail: GetChallengeDetailUseCase,
    private val hasUserParticipated: HasUserParticipatedInChallengeUseCase,
    private val isUserLoggedIn: IsUserLoggedInUseCase,
    private val getUserProfile: GetUserProfileUseCase,
) : MviViewModel<ChallengeDetailContract.State, ChallengeDetailContract.Action, ChallengeDetailContract.Effect>(
    ChallengeDetailContract.State(),
) {
    private var startJob: Job? = null

    init {
        loadDetail()
    }

    override fun onAction(action: ChallengeDetailContract.Action) {
        when (action) {
            ChallengeDetailContract.Action.BackClicked -> emitSideEffect(ChallengeDetailContract.Effect.NavigateBack)
            ChallengeDetailContract.Action.RetryClicked -> loadDetail()
            ChallengeDetailContract.Action.StartClicked -> startChallenge()
            ChallengeDetailContract.Action.LoginClicked -> openLogin()
            ChallengeDetailContract.Action.DialogDismissed -> updateUiState { copy(dialog = null) }
            ChallengeDetailContract.Action.CountdownFinished -> finishCountdown()
            ChallengeDetailContract.Action.WinnersClicked -> openWinners()
            is ChallengeDetailContract.Action.StoryClicked -> openStory(action.storyId)
        }
    }

    private fun startChallenge() {
        val detail = uiState.value.detail ?: return
        if (uiState.value.isLoading || detail.status != ChallengeDetailStatus.Active || startJob?.isActive == true) return
        if (!isUserLoggedIn()) {
            updateUiState { copy(dialog = ChallengeDetailContract.Dialog.LoginRequired) }
            return
        }
        startJob = viewModelScope.launch {
//            val user = getUserProfile().first()
//            if (user?.userType == UserType.CHILD && user.isAuthorized) {
                emitSideEffect(ChallengeDetailContract.Effect.NavigateToQuestions(challengeId, detail.title))
//            } else
              //  updateUiState { copy(dialog = ChallengeDetailContract.Dialog.ChildRequired) }
        }
    }

    private fun openLogin() {
        updateUiState { copy(dialog = null) }
        emitSideEffect(ChallengeDetailContract.Effect.NavigateToLogin)
    }

    private fun finishCountdown() {
        updateUiState {
            val current = detail
            if (current?.status == ChallengeDetailStatus.Upcoming && current.startsAt > 0L &&
                System.currentTimeMillis() >= current.startsAt
            ) copy(detail = current.copy(status = ChallengeDetailStatus.Active)) else this
        }
    }

    private fun openWinners() {
        val detail = uiState.value.detail ?: return
        if (!detail.showWinners) return
        val url = detail.winnersUrl ?: return
        emitSideEffect(ChallengeDetailContract.Effect.OpenWinners(url))
    }

    private fun openStory(storyId: Long) {
        if (uiState.value.detail?.stories?.any { it.id == storyId } == true) {
            emitSideEffect(ChallengeDetailContract.Effect.NavigateToPlayer(storyId))
        }
    }

    private fun loadDetail() {
        if (uiState.value.isLoading) return
        updateUiState { copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val participationRequest = async { fetchParticipation() }
            val detailResult = getChallengeDetail(challengeId)
            val participationResult = participationRequest.await()
            val error = (detailResult as? Result.Error)?.error
                ?: (participationResult as? Result.Error)?.error
            updateUiState {
                copy(
                    isLoading = false,
                    errorMessage = error?.toUiText(),
                    detail = if (detailResult is Result.Success && participationResult is Result.Success) {
                        detailResult.data.toPresentation(participationResult.data)
                    } else detail,
                )
            }
        }
    }

    private suspend fun fetchParticipation(): Result<Boolean> =
        if (isUserLoggedIn()) hasUserParticipated(challengeId) else Result.Success(false)

    @AssistedFactory
    interface Factory {
        fun create(challengeId: Long): ChallengeDetailViewModel
    }
}
