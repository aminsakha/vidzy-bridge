package ir.vidzy.app.feature.splash

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.splash.SplashContract.Action
import ir.vidzy.app.feature.splash.SplashContract.Effect
import ir.vidzy.app.feature.splash.SplashContract.State
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.general.*
import kotlinx.coroutines.*
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SplashViewModel
@Inject
constructor(
    private val refreshBannersAtStartupUseCase: RefreshBannersAtStartupUseCase,
    private val readMusicStateUseCase: ReadMusicStateUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : MviViewModel<State, Action, Effect>(initialUiState = State()) {

    init {
        refreshBannersAtStartup()
    }

    override fun onAction(action: Action) {
        when (action) {
            Action.ScreenStarted -> startSplash()
            Action.ExitClicked -> emitSideEffect(Effect.Finish)
        }
    }

    private fun refreshBannersAtStartup() {
        viewModelScope.launch { runCatching { refreshBannersAtStartupUseCase() } }
    }

    private fun startSplash() {
        if (!readMusicStateUseCase()) {
            emitSideEffect(Effect.PlaySplashSound)
        }

        viewModelScope.launch {
            val animationCompletion = async {
                delay(SPLASH_ANIMATION_DURATION)
            }

            val appAccessEnabled =
                when (
                    val result =
                        getRemoteConfigUseCase(
                            BuildConfig.VERSION_CODE,
                            BuildConfig.FLAVOR,
                        )
                ) {
                    is Result.Success -> result.data.appAccessEnabled
                    is Result.Error -> true
                }

            if (!appAccessEnabled) {
                animationCompletion.cancel()
                emitSideEffect(Effect.StopSplashSound)
                updateUiState { copy(isAppAccessDisabled = true) }
                return@launch
            }

            animationCompletion.await()
            emitSideEffect(Effect.NavigateToMain)
        }
    }

    private companion object {
        val SPLASH_ANIMATION_DURATION = 5_670.milliseconds
    }
}
