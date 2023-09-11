package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.android.gms.common.internal.safeparcel.SafeParcelable.Constructor
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.SettingRepositoryUseCase
import javax.inject.Inject


@HiltViewModel
class UsageTimerViewModel @Inject constructor(private val settingRepositoryUseCase: SettingRepositoryUseCase) :
    ViewModel() {

    /**
     * usage timer
     */
    val usageTimerIsFinished = MutableLiveData<Boolean>()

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
}