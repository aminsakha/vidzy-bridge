package ir.kidzyland.story.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.environment.GetEnvironmentTypeUseCase
import ir.kidzyland.domain.usecases.profile.IsMusicMuteUseCase
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val isMusicMuteUseCase: IsMusicMuteUseCase,
    private val getEnvironmentTypeUseCase: GetEnvironmentTypeUseCase
) : BaseViewModel() {

    fun isBackgroundMusicMuted(): Boolean {
        return isMusicMuteUseCase()
    }

    fun getEnvironmentType() = getEnvironmentTypeUseCase()
}
