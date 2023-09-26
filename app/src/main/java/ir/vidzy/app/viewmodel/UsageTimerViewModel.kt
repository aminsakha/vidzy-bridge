package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.internal.safeparcel.SafeParcelable.Constructor
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.SettingRepositoryUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsageTimerViewModel @Inject constructor(private val settingRepositoryUseCase: SettingRepositoryUseCase) :
    ViewModel() {

    /**
     * usage timer
     */
    val usageTimerIsFinished = MutableLiveData<Boolean>()
    var startResumeTime: Long = 0


    private var timerJob: Job? = null


    init {
        usageTimerIsFinished.value = false
    }

    /**
     * setting(timer)
     */
    fun checkAppUsagePermission() {
        usageTimerIsFinished.value = !settingRepositoryUseCase.isPermittedToUseApp()
    }


    fun calculateUsedUsageTime(usageTime: Long) =
        settingRepositoryUseCase.calculateUsedUsageTime(usageTime)

    fun checkAppUsageTimer() {
        if (timerJob == null || timerJob != null && !timerJob!!.isActive)
            timerJob = viewModelScope.launch {
                delay(240000)
                while (true) {
                    calculateUsedUsageTime(System.currentTimeMillis() / 1000 - startResumeTime)
                    startResumeTime = System.currentTimeMillis() / 1000
                    checkAppUsagePermission()
                    delay(240000)
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}