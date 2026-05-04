package ir.vidzy.app.viewmodel

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.domain.usecase.general.ReadMusicStateUseCase
import ir.vidzy.domain.usecase.general.RefreshBannersAtStartupUseCase
import ir.vidzy.domain.usecase.general.ResetCheckUpdateFlagUseCase
import ir.vidzy.domain.usecase.general.SetAppParametersUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val resetCheckUpdateFlagUseCase: ResetCheckUpdateFlagUseCase,
    private val setAppParametersUseCase: SetAppParametersUseCase,
    private val refreshBannersAtStartupUseCase: RefreshBannersAtStartupUseCase,
    private val readMusicStateUseCase: ReadMusicStateUseCase
) : BaseViewModel() {

    init {
        setAppParameters(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
        refreshBannersAtStartup()
    }

    private fun setAppParameters(versionName: String, versionCode: Int) {
        viewModelScope.launch {
            setAppParametersUseCase(versionName, versionCode)
        }
    }

    private fun refreshBannersAtStartup() {
        viewModelScope.launch {
            runCatching {
                refreshBannersAtStartupUseCase()
            }
        }
    }

    fun resetUpdateCheckFlag() {
        viewModelScope.launch {
            resetCheckUpdateFlagUseCase()
        }
    }


    /**
     * evens
     */
    fun isBackgroundMusicMuted(): Boolean {
        return readMusicStateUseCase()
    }

}
