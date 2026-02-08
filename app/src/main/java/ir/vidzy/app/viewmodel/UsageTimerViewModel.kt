package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.usecase.setting.CalculateUsedUsageTimeUseCase
import ir.vidzy.domain.usecase.setting.GetUsedUsageTimeUseCase
import ir.vidzy.domain.usecase.setting.GetWholeUsageTimeUseCase
import ir.vidzy.domain.usecase.setting.IsPermittedToUseAppUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsageTimerViewModel @Inject constructor(
    private val getUsedUsageTimeUseCase: GetUsedUsageTimeUseCase,
    private val isPermittedToUseAppUseCase: IsPermittedToUseAppUseCase,
    private val calculateUsedUsageTimeUseCase: CalculateUsedUsageTimeUseCase,
    private val getWholeUsageTimeUseCase: GetWholeUsageTimeUseCase,
    private val eventManager: EventManager
) :
    ViewModel() {

    /**
     * usage timer
     */
    val usageTimerIsFinished = MutableLiveData<Boolean>()
    val showEndingAppUsageInterval = MutableLiveData<Boolean>()
    var startResumeTime: Long = 0


    private var usageTimerJob: Job? = null

    private val SHOW_ENDIG_APP_USAGE_TIME_INTERVAL = 600


    init {
        usageTimerIsFinished.value = false
        showEndingAppUsageInterval.value = false
    }

    /**
     * setting(timer)
     */
    fun checkAppUsagePermission() {
        usageTimerIsFinished.value = !isPermittedToUseAppUseCase()
        if (usageTimerIsFinished.value == true)
            showFinishTimerDialog()
    }


    fun calculateUsedUsageTime(usageTime: Long) =
        calculateUsedUsageTimeUseCase(usageTime)

    private fun showFinishTimerDialog() {
        eventManager.showFinishTimerDialog()
    }

    fun clickOnExitTimerDialog() {
        eventManager.clickOnExitTimerDialog()
    }

    fun checkAppUsageTimer() {
        if (usageTimerJob == null || usageTimerJob != null && !usageTimerJob!!.isActive)
            usageTimerJob = viewModelScope.launch {
                delay(240000)
                while (true) {
                    ir.kidzy.logger.Logger.d(
                        "checkBeforeFinishingAppUsageTimer",
                        " checkAppUsageTimer"
                    )
                    calculateUsedUsageTime(System.currentTimeMillis() / 1000 - startResumeTime)
                    startResumeTime = System.currentTimeMillis() / 1000
                    checkAppUsagePermission()
                    checkBeforeFinishingAppUsageTimer()
                    delay(240000)
                }
            }
    }

    private fun checkBeforeFinishingAppUsageTimer() {
        val usedUsageTime = getUsedUsageTimeUseCase()
        val wholeUsageTime = getWholeUsageTimeUseCase()
        if (wholeUsageTime >= usedUsageTime && wholeUsageTime - usedUsageTime > 0 && wholeUsageTime - usedUsageTime < SHOW_ENDIG_APP_USAGE_TIME_INTERVAL) {
            showEndingAppUsageInterval.value = true
            ir.kidzy.logger.Logger.d(
                "checkBeforeFinishingAppUsageTimer",
                " usedUsageTime : $usedUsageTime"
            )
            ir.kidzy.logger.Logger.d(
                "checkBeforeFinishingAppUsageTimer",
                " wholeUsageTime : $wholeUsageTime"
            )
            ir.kidzy.logger.Logger.d(
                "checkBeforeFinishingAppUsageTimer",
                " showEndingAppUsageInterval : ${showEndingAppUsageInterval.value}"
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        usageTimerJob?.cancel()
    }

    fun stopCheckingAppUsageTimer() {
        usageTimerJob?.cancel()
    }
}
