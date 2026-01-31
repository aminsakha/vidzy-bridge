package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.profile.GetNightModeUseCase
import ir.kidzyland.domain.usecases.profile.SetNightModeUseCase
import ir.kidzyland.story.model.NightModeUiModel
import ir.kidzyland.story.util.END_DAY_SECONDS
import ir.kidzyland.story.util.START_DAY_SECONDS
import ir.kidzyland.story.util.getDayTimeInSeconds
import javax.inject.Inject

@HiltViewModel
class NightModeViewModel @Inject constructor(
    private val getNightModeUseCase: GetNightModeUseCase,
    private val setNightModeUseCase: SetNightModeUseCase,
    private val eventManager: EventManager,
) : ViewModel() {

    var nightModeSwitch: MutableLiveData<String> = MutableLiveData()
    var isNightMode: MutableLiveData<Boolean> = MutableLiveData()
    private var current: Boolean = false

    fun updateNightMode() {
        nightModeSwitch.value = getNightModeUseCase()
        checkIsNightMode(
            nightModeSwitch.value!!,
        )
    }

    private fun checkIsNightMode(
        mode: String
    ) {
        current = if (mode == NightModeUiModel.AUTO.name) {
            val currentTimeSec = getDayTimeInSeconds(System.currentTimeMillis())
            val startDaySec = START_DAY_SECONDS
            val endDaySec = END_DAY_SECONDS

            currentTimeSec < startDaySec || currentTimeSec > endDaySec
        } else {
            mode == NightModeUiModel.NIGHT.name
        }

        if (current != isNightMode.value) {
            isNightMode.value = current
        }
    }

    fun changeNighMode(nightMode: NightModeUiModel) {
        setNightModeUseCase(nightMode.name)
        sendUserChangedNightModeEvent(nightMode.name)
        updateNightMode()
    }

    private fun sendUserChangedNightModeEvent(mode: String) {
        eventManager.userChangedNightMode(mode)
    }
}
