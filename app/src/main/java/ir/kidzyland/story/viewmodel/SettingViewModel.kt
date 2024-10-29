package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.model.NightMode
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager,
) : BaseViewModel() {


    var nightModeSwitch: MutableLiveData<String> = MutableLiveData()

    fun setNighMode(nightMode: NightMode) {
        profileRepositoryUseCase.setNightMode(nightMode.name)
        nightModeSwitch.value = nightMode.name
        sendUserChangedNightModeEvent(nightMode.name)
    }

    fun checkNightModeForSwitch() {
        nightModeSwitch.value = profileRepositoryUseCase.getNightMode()
    }

    private fun sendUserChangedNightModeEvent(mode: String) {
        eventManager.userChangedNightMode(mode)
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}