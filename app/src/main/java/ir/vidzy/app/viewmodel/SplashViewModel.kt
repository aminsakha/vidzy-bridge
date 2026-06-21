package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.general.*
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class SplashViewModel
@Inject
constructor(
    private val resetCheckUpdateFlagUseCase: ResetCheckUpdateFlagUseCase,
    private val refreshBannersAtStartupUseCase: RefreshBannersAtStartupUseCase,
    private val readMusicStateUseCase: ReadMusicStateUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : BaseViewModel() {

    val appAccessEnabled: MutableLiveData<Boolean> = MutableLiveData()

    init {
        refreshBannersAtStartup()
    }

    private fun refreshBannersAtStartup() {
        viewModelScope.launch { runCatching { refreshBannersAtStartupUseCase() } }
    }

    fun resetUpdateCheckFlag() {
        resetCheckUpdateFlagUseCase()
    }

    fun checkAppAccessEnabled() {
        viewModelScope.launch {
            appAccessEnabled.value =
                when (
                    val result =
                        getRemoteConfigUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR)
                ) {
                    is Result.Success -> result.data.appAccessEnabled
                    is Result.Error -> true
                }
        }
    }

    /** evens */
    fun isBackgroundMusicMuted(): Boolean {
        return readMusicStateUseCase()
    }
}
