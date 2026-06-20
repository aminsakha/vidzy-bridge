package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.domain.usecases.environment.GetEnvironmentTypeUseCase
import ir.kidzyland.domain.usecases.profile.IsMusicMuteUseCase
import ir.kidzyland.story.BuildConfig
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class SplashViewModel
@Inject
constructor(
    private val isMusicMuteUseCase: IsMusicMuteUseCase,
    private val getEnvironmentTypeUseCase: GetEnvironmentTypeUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : BaseViewModel() {

    val appEntryAllowed: MutableLiveData<Boolean> = MutableLiveData()

    fun isBackgroundMusicMuted(): Boolean {
        return isMusicMuteUseCase()
    }

    fun getEnvironmentType() = getEnvironmentTypeUseCase()

    fun checkAppAccess() {
        viewModelScope.launch {
            appEntryAllowed.value =
                when (val result = getRemoteConfigUseCase(BuildConfig.VERSION_CODE)) {
                    is Result.Success -> result.data.appAccessEnable
                    is Result.Error -> true
                }
        }
    }
}
