package ir.vidzy.app.viewmodel

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val updateRepositoryUseCases: UpdateRepositoryUseCases
) : BaseViewModel() {

    init {
        setAppParameters(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
    }

    private fun setAppParameters(versionName: String, versionCode: Int) {
        viewModelScope.launch {
            updateRepositoryUseCases.setAppParameters(versionName, versionCode)
        }
    }

    fun resetUpdateCheckFlag() {
        viewModelScope.launch {
            updateRepositoryUseCases.resetCheckUpdateFlag()
        }
    }

}