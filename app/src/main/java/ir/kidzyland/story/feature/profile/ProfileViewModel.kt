package ir.kidzyland.story.feature.profile

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val isUserLoggedIn: IsUserLoggedInUseCase,
    private val getUserProfile: GetUserProfileUseCase,
) : MviViewModel<ProfileContract.State, ProfileContract.Action, ProfileContract.Effect>(
    initialUiState = ProfileContract.State(
        isGuest = !isUserLoggedIn(),
        isProfileLoading = isUserLoggedIn(),
    ),
) {
    init {
        viewModelScope.launch {
            getUserProfile().collect { user ->
                val isGuest = !isUserLoggedIn()
                updateUiState {
                    copy(
                        isGuest = isGuest,
                        isProfileLoading = false,
                        name = if (isGuest) "" else {
                            user?.name?.takeIf { it.isNotBlank() }
                                ?: user?.phoneNumber.orEmpty()
                        },
                        ssoId = if (isGuest) null else user?.ssoId,
                    )
                }
            }
        }
    }

    override fun onAction(action: ProfileContract.Action) {
        when (action) {
            ProfileContract.Action.DownloadsClicked -> if (!uiState.value.isGuest) {
                emitSideEffect(ProfileContract.Effect.NavigateToDownloads)
            }
            ProfileContract.Action.LoginClicked -> if (uiState.value.isGuest) {
                emitSideEffect(ProfileContract.Effect.NavigateToLogin)
            }
        }
    }
}
