package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val eventManager: EventManager,
    private val baseRepositoryUseCase: BaseRepositoryUseCase
) : BaseViewModel() {

    var finishTimerJob: Job? = null
    val finishActivity: MutableLiveData<Boolean> = MutableLiveData()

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


    fun startFinishTimer() {
        finishTimerJob = viewModelScope.launch {
            delay(15000)
            finishActivity.value = true
        }
    }

    override fun onCleared() {
        finishTimerJob?.cancel()
        super.onCleared()
    }

    /**
     * evens
     */

    fun sendScreenViewEvent(screenName: String?) {
        eventManager.sendScreenViewEvent(screenName)
    }

    fun sendDeviceTypeEvent(userDeviceType: String) {
        eventManager.sendDeviceTypeEvent(userDeviceType)
    }

    fun isBackgroundMusicMuted(): Boolean {
        return baseRepositoryUseCase.readMusicState()
    }

}
